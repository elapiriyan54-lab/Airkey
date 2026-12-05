#!/usr/bin/env python3
"""
AirKey Windows Companion Server
Avionics-Grade Ultra-Low Latency Input Architecture:
  1. Dedicated 5-Byte Binary UDP Fast-Lane (UDP :8767) -> Zero-JSON Cursor & Scroll
  2. UDP Hostname + IPv4 Auto-Discovery ("DISCOVER_QUBIT_DECK" on UDP :8766)
  3. Reliable WebSocket Control Plane (TCP :8765, TCP_NODELAY, IP_TOS=0x10)
  4. Zero-Delay Direct Win32 user32.SendInput (Mouse, Keys, Shortcuts, Tamil UTF-16LE)
  5. Native Win32 CF_UNICODETEXT Clipboard Sync & Clean Eject Input Release

Dependencies:
    pip install websockets
    (Optional on macOS/Linux only: pip install pyautogui)
Run:
    python pc_receiver.py
"""

import asyncio
import ctypes
import json
import socket
import struct
import sys
import time
from typing import List, Optional, Set, Tuple

try:
    import websockets
except ImportError as exc:
    print(f"Missing dependency: {exc}")
    print("Install required package with: pip install websockets")
    sys.exit(1)

try:
    import pyautogui  # Optional fallback ONLY for non-Windows hosts
    pyautogui.PAUSE = 0
    pyautogui.FAILSAFE = False
except ImportError:
    pyautogui = None

HOST = "0.0.0.0"
WS_PORT = 8765
UDP_DISCOVERY_PORT = 8766
UDP_FASTLANE_PORT = 8767
DISCOVERY_MAGIC = "DISCOVER_QUBIT_DECK"

OPCODE_MOVE = 0x01
OPCODE_SCROLL = 0x02

KEY_MAP = {
    "ctrl": "ctrl",
    "control": "ctrl",
    "alt": "alt",
    "shift": "shift",
    "win": "win",
    "super": "win",
    "esc": "esc",
    "escape": "esc",
    "enter": "enter",
    "return": "enter",
    "backspace": "backspace",
    "tab": "tab",
    "space": "space",
    "capslock": "capslock",
    "delete": "delete",
    "del": "delete",
    "printscreen": "printscreen",
    "home": "home",
    "end": "end",
    "pageup": "pageup",
    "pagedown": "pagedown",
    "left": "left",
    "right": "right",
    "up": "up",
    "down": "down",
    "volumemute": "volumemute",
    "volumedown": "volumedown",
    "volumeup": "volumeup",
    "prevtrack": "prevtrack",
    "playpause": "playpause",
    "nexttrack": "nexttrack",
}

# Win32 SendInput constants & C structures
INPUT_MOUSE = 0
INPUT_KEYBOARD = 1

MOUSEEVENTF_MOVE = 0x0001
MOUSEEVENTF_LEFTDOWN = 0x0002
MOUSEEVENTF_LEFTUP = 0x0004
MOUSEEVENTF_RIGHTDOWN = 0x0008
MOUSEEVENTF_RIGHTUP = 0x0010
MOUSEEVENTF_MIDDLEDOWN = 0x0020
MOUSEEVENTF_MIDDLEUP = 0x0040
MOUSEEVENTF_WHEEL = 0x0800
MOUSEEVENTF_HWHEEL = 0x1000

KEYEVENTF_EXTENDEDKEY = 0x0001
KEYEVENTF_KEYUP = 0x0002
KEYEVENTF_UNICODE = 0x0004


class MOUSEINPUT(ctypes.Structure):
    _fields_ = [
        ("dx", ctypes.c_int32),
        ("dy", ctypes.c_int32),
        ("mouseData", ctypes.c_uint32),
        ("dwFlags", ctypes.c_uint32),
        ("time", ctypes.c_uint32),
        ("dwExtraInfo", ctypes.c_size_t),
    ]


class KEYBDINPUT(ctypes.Structure):
    _fields_ = [
        ("wVk", ctypes.c_uint16),
        ("wScan", ctypes.c_uint16),
        ("dwFlags", ctypes.c_uint32),
        ("time", ctypes.c_uint32),
        ("dwExtraInfo", ctypes.c_size_t),
    ]


class HARDWAREINPUT(ctypes.Structure):
    _fields_ = [
        ("uMsg", ctypes.c_uint32),
        ("wParamL", ctypes.c_uint16),
        ("wParamH", ctypes.c_uint16),
    ]


class _INPUT_UNION(ctypes.Union):
    _fields_ = [
        ("mi", MOUSEINPUT),
        ("ki", KEYBDINPUT),
        ("hi", HARDWAREINPUT),
    ]


class INPUT(ctypes.Structure):
    _fields_ = [
        ("type", ctypes.c_uint32),
        ("union", _INPUT_UNION),
    ]


WIN_VK_MAP = {
    "backspace": 0x08,
    "tab": 0x09,
    "enter": 0x0D,
    "shift": 0x10,
    "ctrl": 0x11,
    "alt": 0x12,
    "capslock": 0x14,
    "esc": 0x1B,
    "space": 0x20,
    "pageup": 0x21,
    "pagedown": 0x22,
    "end": 0x23,
    "home": 0x24,
    "left": 0x25,
    "up": 0x26,
    "right": 0x27,
    "down": 0x28,
    "printscreen": 0x2C,
    "insert": 0x2D,
    "delete": 0x2E,
    "win": 0x5B,
    "rwin": 0x5C,
    "f1": 0x70,
    "f2": 0x71,
    "f3": 0x72,
    "f4": 0x73,
    "f5": 0x74,
    "f6": 0x75,
    "f7": 0x76,
    "f8": 0x77,
    "f9": 0x78,
    "f10": 0x79,
    "f11": 0x7A,
    "f12": 0x7B,
    "volumemute": 0xAD,
    "volumedown": 0xAE,
    "volumeup": 0xAF,
    "nexttrack": 0xB0,
    "prevtrack": 0xB1,
    "playpause": 0xB3,
    ";": 0xBA,
    "=": 0xBB,
    ",": 0xBC,
    "-": 0xBD,
    ".": 0xBE,
    "/": 0xBF,
    "`": 0xC0,
    "[": 0xDB,
    "\\": 0xDC,
    "]": 0xDD,
    "'": 0xDE,
}
for _c in "0123456789":
    WIN_VK_MAP[_c] = ord(_c)
for _c in "abcdefghijklmnopqrstuvwxyz":
    WIN_VK_MAP[_c] = ord(_c.upper())

EXTENDED_VK_CODES = {
    0x21, 0x22, 0x23, 0x24, 0x25, 0x26, 0x27, 0x28,
    0x2C, 0x2D, 0x2E, 0x5B, 0x5C, 0xAD, 0xAE, 0xAF, 0xB0, 0xB1, 0xB3,
}

_IS_WINDOWS = sys.platform.startswith("win")
_held_mouse_buttons: Set[str] = set()
_held_vks: Set[int] = set()
_shutdown_event: Optional[asyncio.Event] = None
_eject_requested = False

MODIFIER_VKS = (
    0x10, 0x11, 0x12, 0x5B, 0x5C,
    0xA0, 0xA1, 0xA2, 0xA3, 0xA4, 0xA5,
)

if _IS_WINDOWS:
    _user32 = ctypes.windll.user32
    _kernel32 = ctypes.windll.kernel32
    _user32.SendInput.argtypes = [ctypes.c_uint32, ctypes.POINTER(INPUT), ctypes.c_int]
    _user32.SendInput.restype = ctypes.c_uint32
    _user32.VkKeyScanW.argtypes = [ctypes.c_uint16]
    _user32.VkKeyScanW.restype = ctypes.c_int16
    _user32.MapVirtualKeyW.argtypes = [ctypes.c_uint32, ctypes.c_uint32]
    _user32.MapVirtualKeyW.restype = ctypes.c_uint32
    _user32.GetAsyncKeyState.argtypes = [ctypes.c_int]
    _user32.GetAsyncKeyState.restype = ctypes.c_int16
    _user32.OpenClipboard.argtypes = [ctypes.c_void_p]
    _user32.OpenClipboard.restype = ctypes.c_int
    _user32.EmptyClipboard.argtypes = []
    _user32.EmptyClipboard.restype = ctypes.c_int
    _user32.SetClipboardData.argtypes = [ctypes.c_uint32, ctypes.c_void_p]
    _user32.SetClipboardData.restype = ctypes.c_void_p
    _user32.CloseClipboard.argtypes = []
    _user32.CloseClipboard.restype = ctypes.c_int

    _kernel32.GlobalAlloc.argtypes = [ctypes.c_uint32, ctypes.c_size_t]
    _kernel32.GlobalAlloc.restype = ctypes.c_void_p
    _kernel32.GlobalLock.argtypes = [ctypes.c_void_p]
    _kernel32.GlobalLock.restype = ctypes.c_void_p
    _kernel32.GlobalUnlock.argtypes = [ctypes.c_void_p]
    _kernel32.GlobalUnlock.restype = ctypes.c_int
    _kernel32.GlobalFree.argtypes = [ctypes.c_void_p]
    _kernel32.GlobalFree.restype = ctypes.c_void_p
else:
    _user32 = None
    _kernel32 = None


def _send_win32_inputs(events: List[INPUT]) -> None:
    if not events or _user32 is None:
        return
    arr = (INPUT * len(events))(*events)
    _user32.SendInput(len(events), arr, ctypes.sizeof(INPUT))


def _request_eject_shutdown() -> None:
    global _eject_requested
    _eject_requested = True
    if _shutdown_event is not None:
        _shutdown_event.set()


def _make_mouse_input(flags: int, dx: int = 0, dy: int = 0, mouse_data: int = 0) -> INPUT:
    inp = INPUT()
    inp.type = INPUT_MOUSE
    inp.union.mi.dx = int(dx)
    inp.union.mi.dy = int(dy)
    inp.union.mi.mouseData = ctypes.c_ulong(mouse_data & 0xFFFFFFFF).value
    inp.union.mi.dwFlags = flags
    inp.union.mi.time = 0
    inp.union.mi.dwExtraInfo = 0
    return inp


def _make_vk_input(vk: int, key_up: bool = False) -> INPUT:
    scan = _user32.MapVirtualKeyW(vk, 0) if _user32 is not None else 0
    flags = KEYEVENTF_KEYUP if key_up else 0
    if vk in EXTENDED_VK_CODES:
        flags |= KEYEVENTF_EXTENDEDKEY
    inp = INPUT()
    inp.type = INPUT_KEYBOARD
    inp.union.ki.wVk = vk
    inp.union.ki.wScan = scan
    inp.union.ki.dwFlags = flags
    inp.union.ki.time = 0
    inp.union.ki.dwExtraInfo = 0
    return inp


def _resolve_vk_and_mods(token: str) -> Tuple[Optional[int], List[int]]:
    mapped = normalize_key(token)
    if mapped in WIN_VK_MAP:
        return WIN_VK_MAP[mapped], []
    if len(token) == 1 and _user32 is not None:
        res = _user32.VkKeyScanW(ord(token))
        if res != -1:
            vk = res & 0xFF
            shift_state = (res >> 8) & 0xFF
            mods: List[int] = []
            if shift_state & 0x01:
                mods.append(0x10)  # VK_SHIFT
            if shift_state & 0x02:
                mods.append(0x11)  # VK_CONTROL
            if shift_state & 0x04:
                mods.append(0x12)  # VK_MENU (Alt)
            return vk, mods
    return None, []


def dispatch_move(dx: float, dy: float) -> None:
    ix = int(round(dx))
    iy = int(round(dy))
    if ix == 0 and iy == 0:
        return
    if _IS_WINDOWS:
        _send_win32_inputs([_make_mouse_input(MOUSEEVENTF_MOVE, dx=ix, dy=iy)])
    elif pyautogui is not None:
        pyautogui.moveRel(ix, iy, _pause=False)


def dispatch_mouse_button(flags: int) -> None:
    if flags == MOUSEEVENTF_LEFTDOWN:
        _held_mouse_buttons.add("left")
    elif flags == MOUSEEVENTF_LEFTUP:
        _held_mouse_buttons.discard("left")
    elif flags == MOUSEEVENTF_RIGHTDOWN:
        _held_mouse_buttons.add("right")
    elif flags == MOUSEEVENTF_RIGHTUP:
        _held_mouse_buttons.discard("right")
    elif flags == MOUSEEVENTF_MIDDLEDOWN:
        _held_mouse_buttons.add("middle")
    elif flags == MOUSEEVENTF_MIDDLEUP:
        _held_mouse_buttons.discard("middle")

    if _IS_WINDOWS:
        _send_win32_inputs([_make_mouse_input(flags)])
    elif pyautogui is not None:
        if flags == MOUSEEVENTF_LEFTDOWN:
            pyautogui.mouseDown(button="left", _pause=False)
        elif flags == MOUSEEVENTF_LEFTUP:
            pyautogui.mouseUp(button="left", _pause=False)
        elif flags == MOUSEEVENTF_RIGHTDOWN:
            pyautogui.mouseDown(button="right", _pause=False)
        elif flags == MOUSEEVENTF_RIGHTUP:
            pyautogui.mouseUp(button="right", _pause=False)
        elif flags == MOUSEEVENTF_MIDDLEDOWN:
            pyautogui.mouseDown(button="middle", _pause=False)
        elif flags == MOUSEEVENTF_MIDDLEUP:
            pyautogui.mouseUp(button="middle", _pause=False)


def release_modifiers() -> None:
    """Releases any held or logically-stuck modifier keys so typing/clicking behaves cleanly."""
    if _IS_WINDOWS and _user32 is not None:
        release_events: List[INPUT] = []
        to_release = set(_held_vks)
        for mod_vk in MODIFIER_VKS:
            if mod_vk in to_release or (_user32.GetAsyncKeyState(mod_vk) & 0x8000):
                release_events.append(_make_vk_input(mod_vk, key_up=True))
        if release_events:
            _send_win32_inputs(release_events)
        _held_vks.clear()
    elif pyautogui is not None:
        for mod_name in ("ctrl", "shift", "alt", "win"):
            try:
                pyautogui.keyUp(mod_name, _pause=False)
            except Exception:
                pass


def release_all_inputs() -> None:
    """Releases all mouse buttons & keyboard modifiers held by AirKey to prevent desktop glitches."""
    release_modifiers()
    if "left" in _held_mouse_buttons:
        dispatch_mouse_button(MOUSEEVENTF_LEFTUP)
    elif _IS_WINDOWS and _user32 is not None and (_user32.GetAsyncKeyState(0x01) & 0x8000):
        _send_win32_inputs([_make_mouse_input(MOUSEEVENTF_LEFTUP)])

    if "right" in _held_mouse_buttons:
        dispatch_mouse_button(MOUSEEVENTF_RIGHTUP)
    elif _IS_WINDOWS and _user32 is not None and (_user32.GetAsyncKeyState(0x02) & 0x8000):
        _send_win32_inputs([_make_mouse_input(MOUSEEVENTF_RIGHTUP)])

    if "middle" in _held_mouse_buttons:
        dispatch_mouse_button(MOUSEEVENTF_MIDDLEUP)
    elif _IS_WINDOWS and _user32 is not None and (_user32.GetAsyncKeyState(0x04) & 0x8000):
        _send_win32_inputs([_make_mouse_input(MOUSEEVENTF_MIDDLEUP)])
    _held_mouse_buttons.clear()


def dispatch_mouse_click(button: str) -> None:
    if _IS_WINDOWS:
        if button == "right":
            _send_win32_inputs([
                _make_mouse_input(MOUSEEVENTF_RIGHTDOWN),
                _make_mouse_input(MOUSEEVENTF_RIGHTUP),
            ])
        else:
            _send_win32_inputs([
                _make_mouse_input(MOUSEEVENTF_LEFTDOWN),
                _make_mouse_input(MOUSEEVENTF_LEFTUP),
            ])
    elif pyautogui is not None:
        pyautogui.click(button=button, _pause=False)


def dispatch_scroll(dx: float, dy: float) -> None:
    if _IS_WINDOWS:
        events: List[INPUT] = []
        if abs(dy) >= 0.1:
            wheel = int(round(dy * 30.0))
            if wheel == 0:
                wheel = 24 if dy > 0 else -24
            events.append(_make_mouse_input(MOUSEEVENTF_WHEEL, mouse_data=wheel))
        if abs(dx) >= 0.1:
            hwheel = int(round(dx * 30.0))
            if hwheel == 0:
                hwheel = 24 if dx > 0 else -24
            events.append(_make_mouse_input(MOUSEEVENTF_HWHEEL, mouse_data=hwheel))
        if events:
            _send_win32_inputs(events)
    elif pyautogui is not None:
        if abs(dy) >= 0.25:
            steps = int(round(dy * 3.0)) or (1 if dy > 0 else -1)
            pyautogui.scroll(steps, _pause=False)
        if abs(dx) >= 0.25 and hasattr(pyautogui, "hscroll"):
            hsteps = int(round(dx * 3.0)) or (1 if dx > 0 else -1)
            pyautogui.hscroll(hsteps, _pause=False)


def dispatch_hotkey(keys: List[str]) -> None:
    if not keys:
        return
    if _IS_WINDOWS:
        vks: List[int] = []
        for raw in keys:
            vk, implicit_mods = _resolve_vk_and_mods(raw)
            if vk is None:
                continue
            for m in implicit_mods:
                if m not in vks:
                    vks.append(m)
            vks.append(vk)
        if not vks:
            return
        events = [_make_vk_input(vk, key_up=False) for vk in vks]
        events.extend(_make_vk_input(vk, key_up=True) for vk in reversed(vks))
        _send_win32_inputs(events)
    elif pyautogui is not None:
        mapped = [normalize_key(str(k)) for k in keys if str(k).strip()]
        if mapped:
            pyautogui.hotkey(*mapped, _pause=False)


def set_windows_clipboard_text(text: str) -> bool:
    """Writes UTF-16LE CF_UNICODETEXT text directly to the Windows clipboard."""
    if not _IS_WINDOWS or _user32 is None or _kernel32 is None:
        return False
    normalized = text.replace("\r\n", "\n").replace("\r", "\n").replace("\n", "\r\n")
    raw_bytes = normalized.encode("utf-16-le") + b"\x00\x00"
    for _ in range(6):
        if _user32.OpenClipboard(None):
            try:
                _user32.EmptyClipboard()
                h_mem = _kernel32.GlobalAlloc(0x0002, len(raw_bytes))
                if not h_mem:
                    return False
                ptr = _kernel32.GlobalLock(h_mem)
                if not ptr:
                    _kernel32.GlobalFree(h_mem)
                    return False
                try:
                    ctypes.memmove(ptr, raw_bytes, len(raw_bytes))
                finally:
                    _kernel32.GlobalUnlock(h_mem)
                if not _user32.SetClipboardData(13, h_mem):
                    _kernel32.GlobalFree(h_mem)
                    return False
                return True
            finally:
                _user32.CloseClipboard()
        time.sleep(0.015)
    return False


def _send_unicode_segment(segment: str) -> None:
    if not segment:
        return
    if not _IS_WINDOWS:
        if pyautogui is not None:
            pyautogui.write(segment, interval=0)
        return

    # 24 codepoints keeps SendInput bursts compact & avoids dropping chars in terminals/browsers
    chunk_size = 24
    for offset in range(0, len(segment), chunk_size):
        chunk = segment[offset:offset + chunk_size]
        utf16_bytes = chunk.encode("utf-16-le")
        unit_count = len(utf16_bytes) // 2
        if unit_count == 0:
            continue
        code_units = struct.unpack(f"<{unit_count}H", utf16_bytes)
        events = (INPUT * (unit_count * 2))()
        for i, unit in enumerate(code_units):
            down = events[2 * i]
            down.type = INPUT_KEYBOARD
            down.union.ki.wVk = 0
            down.union.ki.wScan = unit
            down.union.ki.dwFlags = KEYEVENTF_UNICODE
            down.union.ki.time = 0
            down.union.ki.dwExtraInfo = 0

            up = events[2 * i + 1]
            up.type = INPUT_KEYBOARD
            up.union.ki.wVk = 0
            up.union.ki.wScan = unit
            up.union.ki.dwFlags = KEYEVENTF_UNICODE | KEYEVENTF_KEYUP
            up.union.ki.time = 0
            up.union.ki.dwExtraInfo = 0

        _user32.SendInput(len(events), events, ctypes.sizeof(INPUT))
        if offset + chunk_size < len(segment):
            time.sleep(0.004)


def send_unicode_text(text: str) -> None:
    """
    Types arbitrary Unicode text (English, URLs, notes, Tamil U+0B80..U+0BFF)
    directly into the focused Windows application via chunked SendInput KEYEVENTF_UNICODE,
    preserving newlines and tabs reliably.
    """
    if not text:
        return

    release_modifiers()

    if not _IS_WINDOWS:
        if pyautogui is not None:
            pyautogui.write(text, interval=0)
        return

    normalized = text.replace("\r\n", "\n").replace("\r", "\n")
    lines = normalized.split("\n")
    for line_idx, line in enumerate(lines):
        if "\t" in line:
            tab_parts = line.split("\t")
            for tab_idx, part in enumerate(tab_parts):
                _send_unicode_segment(part)
                if tab_idx < len(tab_parts) - 1:
                    dispatch_hotkey(["tab"])
                    time.sleep(0.005)
        else:
            _send_unicode_segment(line)

        if line_idx < len(lines) - 1:
            dispatch_hotkey(["enter"])
            time.sleep(0.005)


def dispatch_clipboard_sync(text: str) -> None:
    """
    Places text onto Windows' native CF_UNICODETEXT clipboard and dispatches Ctrl+V,
    falling back cleanly to SendInput Unicode typing on non-Windows hosts or clipboard lock.
    """
    if not text:
        return
    release_modifiers()
    if _IS_WINDOWS and set_windows_clipboard_text(text):
        time.sleep(0.025)
        dispatch_hotkey(["ctrl", "v"])
    else:
        send_unicode_text(text)


def resolve_ip_for_peer(peer_ip: str) -> str:
    """Determines the laptop interface IPv4 address used to reach the phone."""
    try:
        with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as s:
            s.connect((peer_ip, 80))
            return s.getsockname()[0]
    except OSError:
        ips = detect_active_ipv4_addresses()
        return ips[0] if ips else "127.0.0.1"


def detect_active_ipv4_addresses() -> List[str]:
    """Detects active Wi-Fi / Hotspot IPv4 addresses on the laptop."""
    candidates: List[str] = []
    try:
        with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as s:
            s.connect(("8.8.8.8", 80))
            primary_ip = s.getsockname()[0]
            if primary_ip and not primary_ip.startswith("127."):
                candidates.append(primary_ip)
    except OSError:
        pass

    try:
        hostname = socket.gethostname()
        for info in socket.getaddrinfo(hostname, None, socket.AF_INET):
            ip = info[4][0]
            if ip and not ip.startswith("127.") and ip not in candidates:
                candidates.append(ip)
    except OSError:
        pass

    return candidates


def normalize_key(name: str) -> str:
    lowered = name.strip().lower()
    return KEY_MAP.get(lowered, name if len(name) == 1 else lowered)


def decode_fastlane_packet(data: bytes) -> Optional[Tuple[int, int, int]]:
    """Unpacks a 5-byte big-endian binary fast-lane packet: [opcode, dx_hi, dx_lo, dy_hi, dy_lo]."""
    if len(data) < 5:
        return None
    opcode, dx, dy = struct.unpack(">bhh", data[:5])
    return opcode, dx, dy


def process_fastlane_packet(data: bytes) -> bool:
    unpacked = decode_fastlane_packet(data)
    if unpacked is None:
        return False
    opcode, dx, dy = unpacked
    if opcode == OPCODE_MOVE:
        dispatch_move(dx, dy)
        return True
    if opcode == OPCODE_SCROLL:
        dispatch_scroll(dx / 10.0, dy / 10.0)
        return True
    return False


def handle_event(payload: dict) -> None:
    event_type = payload.get("type")

    if event_type == "move":
        dx = float(payload.get("dx", 0.0))
        dy = float(payload.get("dy", 0.0))
        dispatch_move(dx, dy)

    elif event_type == "left_down":
        dispatch_mouse_button(MOUSEEVENTF_LEFTDOWN)

    elif event_type == "left_up":
        dispatch_mouse_button(MOUSEEVENTF_LEFTUP)

    elif event_type == "left_click":
        dispatch_mouse_click("left")

    elif event_type == "middle_click":
        dispatch_mouse_click("middle")

    elif event_type == "right_click":
        dispatch_mouse_click("right")

    elif event_type == "scroll":
        dx = float(payload.get("dx", 0.0))
        dy = float(payload.get("dy", 0.0))
        dispatch_scroll(dx, dy)

    elif event_type == "shortcut":
        raw_keys = payload.get("keys", [])
        keys = [str(k).strip() for k in raw_keys if str(k).strip()]
        dispatch_hotkey(keys)

    elif event_type == "key_press":
        key = str(payload.get("key", ""))
        modifiers = [str(m).strip() for m in payload.get("modifiers", []) if str(m).strip()]
        if not key:
            return
        if modifiers:
            dispatch_hotkey([*modifiers, key])
        elif ord(key[0]) > 127 or (len(key) == 1 and key.isupper()):
            send_unicode_text(key)
        else:
            dispatch_hotkey([key])

    elif event_type == "type_text":
        text = str(payload.get("text", ""))
        if text:
            send_unicode_text(text)

    elif event_type == "clipboard_sync":
        text = str(payload.get("text", ""))
        if text:
            dispatch_clipboard_sync(text)

    elif event_type == "release_all":
        release_all_inputs()

    elif event_type == "media_control":
        action = str(payload.get("action", "")).strip().lower()
        if action in ("playpause", "prevtrack", "nexttrack", "volumemute", "volumedown", "volumeup"):
            dispatch_hotkey([action])

    elif event_type == "presentation_control":
        action = str(payload.get("action", "")).strip().lower()
        pres_map = {
            "start": ["f5"],
            "from_current": ["shift", "f5"],
            "prev_slide": ["left"],
            "next_slide": ["right"],
            "black_screen": ["b"],
            "exit": ["esc"],
        }
        seq = pres_map.get(action)
        if seq:
            dispatch_hotkey(seq)


class UdpDiscoveryProtocol(asyncio.DatagramProtocol):
    def __init__(self, hostname: str):
        self.hostname = hostname
        self.transport = None

    def connection_made(self, transport):
        self.transport = transport

    def datagram_received(self, data: bytes, addr):
        try:
            message = data.decode("utf-8", errors="ignore").strip()
        except Exception:
            return
        if DISCOVERY_MAGIC in message and self.transport is not None:
            peer_ip = addr[0]
            local_ip = resolve_ip_for_peer(peer_ip)
            reply = json.dumps({
                "service": "AIRKEY_RECEIVER",
                "hostname": self.hostname,
                "ip": local_ip,
                "port": WS_PORT,
                "udp_port": UDP_FASTLANE_PORT,
            }).encode("utf-8")
            self.transport.sendto(reply, addr)
            print(
                f"[Discovery] Replied to {peer_ip} -> "
                f"{self.hostname} (WS {local_ip}:{WS_PORT}, UDP :{UDP_FASTLANE_PORT})"
            )


class UdpFastLaneProtocol(asyncio.DatagramProtocol):
    def datagram_received(self, data: bytes, addr):
        try:
            process_fastlane_packet(data)
        except Exception as exc:
            print(f"[!] Fast-Lane UDP error: {exc}")


async def client_handler(websocket) -> None:
    transport = getattr(websocket, "transport", None)
    if transport is not None:
        sock = transport.get_extra_info("socket")
        if sock is not None:
            try:
                sock.setsockopt(socket.IPPROTO_TCP, socket.TCP_NODELAY, 1)
                sock.setsockopt(socket.IPPROTO_IP, socket.IP_TOS, 0x10)
            except OSError:
                pass

    remote = websocket.remote_address
    print(f"[+] Phone connected: {remote}")
    try:
        async for message in websocket:
            try:
                data = json.loads(message)
                if not isinstance(data, dict):
                    continue
                msg_type = data.get("type")
                if msg_type == "ping":
                    await websocket.send(json.dumps({
                        "type": "pong",
                        "ts": data.get("ts"),
                    }))
                elif msg_type in ("eject", "shutdown_server"):
                    print(f"[Eject] Shutdown requested by {remote}. Releasing all inputs & closing...")
                    release_all_inputs()
                    try:
                        await websocket.send(json.dumps({"type": "eject_ack"}))
                    except Exception:
                        pass
                    try:
                        await websocket.close(1000, "Ejected by AirKey")
                    except Exception:
                        pass
                    _request_eject_shutdown()
                    break
                else:
                    handle_event(data)
            except json.JSONDecodeError:
                pass
            except Exception as exc:
                print(f"[!] Event error: {exc}")
    except websockets.ConnectionClosed:
        pass
    finally:
        release_all_inputs()
        print(f"[-] Phone disconnected (all held inputs released): {remote}")


async def main() -> None:
    global _shutdown_event
    _shutdown_event = asyncio.Event()
    hostname = socket.gethostname()
    ips = detect_active_ipv4_addresses()
    loop = asyncio.get_running_loop()

    discovery_transport, _ = await loop.create_datagram_endpoint(
        lambda: UdpDiscoveryProtocol(hostname),
        local_addr=(HOST, UDP_DISCOVERY_PORT),
        allow_broadcast=True,
    )
    fastlane_transport, _ = await loop.create_datagram_endpoint(
        lambda: UdpFastLaneProtocol(),
        local_addr=(HOST, UDP_FASTLANE_PORT),
    )

    print("=" * 66)
    print("  AirKey Windows Receiver (Avionics 120Hz UDP Fast-Lane + WS)")
    print("=" * 66)
    print(f"  Laptop Hostname  : {hostname}")
    print(f"  UDP Fast-Lane    : port {UDP_FASTLANE_PORT} (5-byte binary cursor/scroll)")
    print(f"  UDP Auto-Discover: port {UDP_DISCOVERY_PORT} (magic: {DISCOVERY_MAGIC})")
    print("  Input Injection  : " + ("Win32 user32.SendInput (Zero-Delay)" if _IS_WINDOWS else "POSIX Fallback"))
    print("  Clipboard Sync   : Win32 CF_UNICODETEXT + Ctrl+V (Tamil & URLs Ready)")
    print("  Latency Telemetry: Application Ping/Pong + TCP_NODELAY + IP_TOS")
    print("  Unicode Typing   : UTF-16LE SendInput KEYEVENTF_UNICODE (Tamil Ready)")
    if ips:
        print("  WebSocket URL(s):")
        for ip in ips:
            print(f"    -> ws://{ip}:{WS_PORT}  (+ UDP :{UDP_FASTLANE_PORT})")
    else:
        print(f"  Listening on WS :{WS_PORT} / UDP :{UDP_FASTLANE_PORT}")
    print("=" * 66)
    print("  Press Ctrl+C to stop server, or tap Eject in AirKey.\n")

    try:
        async with websockets.serve(
            client_handler,
            HOST,
            WS_PORT,
            ping_interval=15,
            ping_timeout=20,
            max_queue=64,
            close_timeout=0.5,
        ) as server:
            await _shutdown_event.wait()
            server.close()
    finally:
        release_all_inputs()
        fastlane_transport.close()
        discovery_transport.close()


if __name__ == "__main__":
    try:
        asyncio.run(main())
    except KeyboardInterrupt:
        release_all_inputs()
        print("\nServer stopped.")
    if _eject_requested:
        print("[Eject] AirKey PC Receiver closed cleanly.")
        sys.exit(42)
