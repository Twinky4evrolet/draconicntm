#!/usr/bin/env python3
"""Generates 16x16 textures for the draconicntm addon.

* module/  : dark "chip" with a tier-coloured border and a trefoil
             (radiation = yellow, digamma = green).
* item/    : orb sprites for the crafting cores (Dragon Core chain, Radiation Core,
             Digamma Core).
Pure-python PNG writer (no external deps).
"""
import struct
import zlib
import math
import os

BASE_DIR = os.path.join(os.path.dirname(__file__), '..', 'src', 'main', 'resources',
                        'assets', 'draconicntm', 'textures')
OUT_DIR = os.path.join(BASE_DIR, 'module')
ITEM_DIR = os.path.join(BASE_DIR, 'item')

# border low/high RGB
TIERS = {
    'draconic_rad_shield': (0xa8, 0x6e, 0x1c, 0xf0, 0xc0, 0x50),
    'chaotic_rad_shield': (0x6c, 0x2f, 0xa8, 0xb5, 0x6d, 0xf0),
    'chaotic_digamma_shield': (0x7a, 0x1c, 0x7a, 0xe0, 0x6c, 0xd0),
}

PANEL = (0x13, 0x15, 0x1c, 255)
PANEL_DARK = (0x0c, 0x0d, 0x13, 255)
RAD_LIGHT = (0xf2, 0xd2, 0x1e, 255)
RAD_DARK = (0x9a, 0x84, 0x0e, 255)
DIGAMMA_LIGHT = (0x7d, 0xf2, 0x8c, 255)
DIGAMMA_DARK = (0x2c, 0x8a, 0x4a, 255)

BLACK = (0, 0, 0, 255)
WHITE = (255, 255, 255, 255)

# Core orbs: name -> (base, highlight, gem, ring or None)
CORES = {
    'item_dragon_core':            ((0x3a, 0x2f, 0x9a), (0x8f, 0x8a, 0xf0), (0x6c, 0xe8, 0xe0), None),
    'item_dense_dragon_core':      ((0x4a, 0x24, 0xa8), (0xa6, 0x7c, 0xf5), (0x8a, 0xf0, 0xe8), (0x7c, 0x6c, 0xd8)),
    'item_compressed_dragon_core': ((0x5c, 0x1a, 0xa8), (0xc0, 0x6c, 0xf0), (0xb0, 0xf0, 0xff), (0x9c, 0x5c, 0xe0)),
    'item_enriched_dragon_core':   ((0x78, 0x16, 0x9c), (0xe0, 0x60, 0xe8), (0xff, 0xd8, 0x70), (0xc0, 0x4c, 0xd0)),
    'item_crystalline_dragon_core': ((0x96, 0x14, 0x80), (0xf5, 0x5c, 0xd0), (0xff, 0xe8, 0xa0), (0xe0, 0x48, 0xc0)),
    'item_draconic_singularity':   ((0x24, 0x16, 0x52), (0x8a, 0x5c, 0xff), (0x7c, 0xf5, 0xff), (0x5c, 0x3c, 0xff)),
    'item_draconic_nexus':         ((0x6a, 0x3a, 0x08), (0xff, 0xb0, 0x30), (0xff, 0xf0, 0x90), (0xff, 0xc8, 0x48)),
    'item_ascendant_dragon_core':  ((0x9a, 0x6a, 0x10), (0xff, 0xe0, 0x70), (0x9c, 0xff, 0xff), (0xff, 0xf0, 0xa0)),
    'item_rad_core':               ((0x8a, 0x6a, 0x10), (0xff, 0xd8, 0x40), (0x2a, 0x26, 0x10), (0xf2, 0xd2, 0x1e)),
    'item_digamma_core':           ((0x1c, 0x6a, 0x3a), (0x6c, 0xf0, 0x8c), (0xf0, 0x6c, 0xd0), (0x3c, 0xc0, 0x6c)),
}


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
    t = max(0.0, min(1.0, t))
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(4))


def rgb(c):
    return (c[0], c[1], c[2], 255)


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
                img[y][x] = mix(PANEL, WHITE, shade * 0.5) if y <= 5 else mix(PANEL, BLACK, shade)
    return b''.join(bytes(v) for row in img for v in row)


def gen_orb(base, hi, gem, ring=None):
    """16x16 glowing orb with a diamond-shaped gem in the middle."""
    base = rgb(base)
    hi = rgb(hi)
    gem = rgb(gem)
    ring = rgb(ring) if ring is not None else None
    img = [[None] * 16 for _ in range(16)]
    cx = cy = 7.5
    for y in range(16):
        for x in range(16):
            dx, dy = x - cx, y - cy
            d = math.hypot(dx, dy)
            if d > 7.3:
                img[y][x] = (0, 0, 0, 0)
                continue
            if d > 6.3:
                img[y][x] = mix(base, BLACK, 0.78)
                continue
            # light from the top-left
            t = 0.5 + (-(dx + dy)) / 15.0
            col = mix(base, hi, t * 0.85)
            if ring is not None and 4.2 < d <= 5.1:
                col = mix(col, ring, 0.85)
            if d > 5.6:
                col = mix(col, BLACK, 0.25)
            diamond = abs(dx) + abs(dy)
            if diamond <= 2.1:
                col = gem
            elif diamond <= 3.0:
                col = mix(gem, col, 0.45)
            img[y][x] = col
    return b''.join(bytes(v) for row in img for v in row)


def main():
    os.makedirs(OUT_DIR, exist_ok=True)
    os.makedirs(ITEM_DIR, exist_ok=True)

    for name, tier in TIERS.items():
        if 'digamma' in name:
            data = gen(name, tier, DIGAMMA_LIGHT, DIGAMMA_DARK)
        else:
            data = gen(name, tier, RAD_LIGHT, RAD_DARK)
        path = os.path.join(OUT_DIR, name + '.png')
        write_png(path, 16, 16, data)
        print('wrote', os.path.normpath(path))

    for name, (base, hi, gem, ring) in CORES.items():
        data = gen_orb(base, hi, gem, ring)
        path = os.path.join(ITEM_DIR, name + '.png')
        write_png(path, 16, 16, data)
        print('wrote', os.path.normpath(path))


if __name__ == '__main__':
    main()
