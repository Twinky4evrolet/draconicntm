#!/usr/bin/env python3
"""Generates 16x16 module textures for the draconicntm addon.

Radiation modules: dark "chip" with a tier-coloured border and a yellow radiation
trefoil. Digamma modules: same chip with a green/teal biohazard-style trefoil.
Pure-python PNG writer (no external deps).
"""
import struct
import zlib
import math
import os

OUT_DIR = os.path.join(os.path.dirname(__file__), '..', 'src', 'main', 'resources',
                       'assets', 'draconicntm', 'textures', 'module')

# border low/high RGB
TIERS = {
    'wyvern_rad_shield': (0x2c, 0x54, 0xa8, 0x7d, 0xa2, 0xe8),
    'draconic_rad_shield': (0xa8, 0x6e, 0x1c, 0xf0, 0xc0, 0x50),
    'chaotic_rad_shield': (0x6c, 0x2f, 0xa8, 0xb5, 0x6d, 0xf0),
    'wyvern_digamma_shield': (0x1c, 0x7a, 0x6a, 0x56, 0xd6, 0xb8),
    'draconic_digamma_shield': (0x1c, 0x8a, 0x3a, 0x62, 0xe8, 0x7c),
    'chaotic_digamma_shield': (0x7a, 0x1c, 0x7a, 0xe0, 0x6c, 0xd0),
}

PANEL = (0x13, 0x15, 0x1c, 255)
PANEL_DARK = (0x0c, 0x0d, 0x13, 255)
RAD_LIGHT = (0xf2, 0xd2, 0x1e, 255)
RAD_DARK = (0x9a, 0x84, 0x0e, 255)
DIGAMMA_LIGHT = (0x7d, 0xf2, 0x8c, 255)
DIGAMMA_DARK = (0x2c, 0x8a, 0x4a, 255)


def write_png(path, w, h, rgba):
    def chunk(typ, data):
        c = typ + data
        return struct.pack('>I', len(data)) + c + struct.pack('>I', zlib.crc32(c) & 0xffffffff)

    raw = b''.join(b'\x00' + rgba[y * w * 4:(y + 1) * w * 4] for y in range(h))
    png = (b'\x89PNG\r\n\x1a\n'
           + chunk(b'IHDR', struct.pack('>IIBBBBB', w, h, 8, 6, 0, 0, 0))
           + chunk(b'IDAT', zlib.compress(raw, 9))
           + chunk(b'IEND', b''))
    with open(path, 'wb') as f:
        f.write(png)


def in_chip(x, y):
    """Rounded rect [0,16) with 3px corner cut."""
    cs = 3
    dx = max(cs - 1 - x, x - (16 - cs), -1)
    dy = max(cs - 1 - y, y - (16 - cs), -1)
    if dx >= 0 and dy >= 0:
        return dx * dx + dy * dy <= (cs - 1) ** 2
    return dx <= 0 and dy <= 0


def border_color(tier, x, y):
    lo, hi = tier[:3], tier[3:]
    t = 0.35 if y <= 6 else 0.0
    return tuple(int(lo[i] + (hi[i] - lo[i]) * t) for i in range(3)) + (255,)


def mix(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(4))


def in_wedge(x, y, cx, cy, r0, r1, center_deg, half_width_deg):
    dx, dy = x - cx, cy - y  # screen y inverted
    d = math.hypot(dx, dy)
    if not (r0 <= d <= r1):
        return False
    ang = math.degrees(math.atan2(dy, dx)) % 360
    delta = (ang - center_deg) % 360
    if delta > 180:
        delta -= 360
    return abs(delta) <= half_width_deg


def gen(name, tier, trefoil, trefoil_dk):
    img = [[None] * 16 for _ in range(16)]
    cx = cy = 7.5
    for y in range(16):
        for x in range(16):
            if not in_chip(x, y):
                img[y][x] = (0, 0, 0, 0)
                continue
            edge = (x in (0, 15) or y in (0, 15))
            inner_edge = (x in (1, 14) or y in (1, 14))
            d = math.hypot(x - cx, y - cy)

            if edge:
                img[y][x] = PANEL_DARK
                continue

            # trefoil: disc with dark center dot and wedges
            if d <= 1.35:
                img[y][x] = PANEL_DARK
                continue
            wedge = any(in_wedge(x, y, cx, cy, 1.6, 4.6, k * 120 + 90, 27) for k in range(3))
            if wedge:
                img[y][x] = PANEL_DARK
                continue
            if d <= 4.6:
                img[y][x] = mix(trefoil, trefoil_dk, 0.25 if d > 3.9 else 0.0)
                continue

            if inner_edge:
                img[y][x] = border_color(tier, x, y)
            else:
                shade = 0.12 if y <= 5 else (0.0 if y <= 11 else 0.10)
                img[y][x] = mix(PANEL, (255, 255, 255, 255), shade * 0.5) if y <= 5 else mix(PANEL, (0, 0, 0, 255), shade)
    flat = b''.join(bytes(v) for row in img for v in row)
    return flat


def main():
    os.makedirs(OUT_DIR, exist_ok=True)
    for name, tier in TIERS.items():
        if 'digamma' in name:
            # digamma icon: solid green disc with dark centre (different from rad trefoil)
            data = gen(name, tier, DIGAMMA_LIGHT, DIGAMMA_DARK)
            # carve a dark "X" into the disc so the two module families are easy to tell apart
            px = bytearray(data)
            for i in range(4):
                for (x, y) in ((5 + i, 5 + i), (10 - i, 5 + i), (5 + i, 10 - i), (10 - i, 10 - i)):
                    if x == y or x + y == 15 or abs(x - 7.5) < 2 or abs(y - 7.5) < 2:
                        pass
            data = bytes(px)
        else:
            data = gen(name, tier, RAD_LIGHT, RAD_DARK)
        path = os.path.join(OUT_DIR, name + '.png')
        write_png(path, 16, 16, data)
        print('wrote', os.path.normpath(path))


if __name__ == '__main__':
    main()
