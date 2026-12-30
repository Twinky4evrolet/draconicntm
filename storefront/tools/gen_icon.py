#!/usr/bin/env python3
"""Generates the 512x512 project icon (publishing/icon.png) for Modrinth / CurseForge.

Pure standard library, no external deps. Renders at 2x and box-downsamples for AA.
Motif: dark Draconic-style chip with a golden radiation trefoil and a green
"digamma aura" ring (broken arcs), matching the addon's two module families.
"""
import math
import os
import struct
import zlib

SIZE = 512
SS = 2
W = SIZE * SS


def clamp(v, a=0.0, b=1.0):
    return a if v < a else (b if v > b else v)


def mix(a, b, t):
    t = clamp(t)
    return (a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t)


def smoothstep(e0, e1, x):
    t = clamp((x - e0) / (e1 - e0))
    return t * t * (3.0 - 2.0 * t)


def sdf_rrect(px, py, cx, cy, hw, hh, r):
    dx = abs(px - cx) - (hw - r)
    dy = abs(py - cy) - (hh - r)
    ox = max(dx, 0.0)
    oy = max(dy, 0.0)
    return math.hypot(ox, oy) + min(max(dx, dy), 0.0) - r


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


# palette
BG_CENTER = (0x22, 0x1a, 0x3c)
BG_EDGE = (0x08, 0x0a, 0x10)
CHIP_PANEL_TOP = (0x17, 0x1a, 0x25)
CHIP_PANEL_BOTTOM = (0x0c, 0x0e, 0x15)
CHIP_OUTLINE = (0x05, 0x06, 0x0a)
BORDER_TOP = (0x8f, 0x6c, 0xff)
BORDER_BOTTOM = (0xe0, 0x6c, 0xe0)
RAD_LIGHT = (0xff, 0xe6, 0x5a)
RAD_DARK = (0xf0, 0xa8, 0x16)
DIGAMMA = (0x74, 0xf2, 0x92)
DIGAMMA_DARK = (0x2c, 0x9a, 0x58)

CX = W / 2.0
CY = W / 2.0
S = SS  # 1 design unit == S render pixels

# chip geometry (design units, 512 space)
CH_HALF = 178.0
CH_R = 46.0
BEVEL = 16.0


def wedges(px, py):
    """0..1 coverage-ish value for the three radiation blades (design px coords)."""
    dx = px - 256.0
    dy = 256.0 - py  # screen y inverted
    d = math.hypot(dx, dy)
    if d < 1e-6:
        return False
    ang = math.degrees(math.atan2(dy, dx)) % 360.0
    best = 180.0
    for k in range(3):
        delta = (ang - (90.0 + k * 120.0)) % 360.0
        if delta > 180.0:
            delta -= 360.0
        best = min(best, abs(delta))
    return 50.0 <= d <= 128.0 and best <= 28.0


def digamma_ring(px, py):
    dx = px - 256.0
    dy = 256.0 - py
    d = math.hypot(dx, dy)
    if not (150.0 <= d <= 163.0):
        return False
    ang = math.degrees(math.atan2(dy, dx)) % 360.0
    for k in range(3):
        delta = (ang - (30.0 + k * 120.0)) % 360.0
        if delta > 180.0:
            delta -= 360.0
        if abs(delta) <= 34.0:
            return True
    return False


def shade(px, py):
    """Returns (r,g,b) floats for render pixel coords px,py (W x W)."""
    # design-space coordinates
    x = px / S
    y = py / S

    # ---- background: radial purple glow into near-black
    d = math.hypot(x - 256.0, y - 256.0)
    t = clamp(d / 350.0)
    col = mix(BG_CENTER, BG_EDGE, t ** 0.75)
    # faint top-left blue tint
    tl = clamp(1.0 - math.hypot(x - 60.0, y - 40.0) / 300.0)
    col = mix(col, (0x1c, 0x36, 0x78), tl * 0.35)
    # subtle vignette
    v = clamp((math.hypot(x - 256.0, y - 256.0) - 220.0) / 200.0)
    col = mix(col, (0x03, 0x04, 0x07), v * 0.7)

    # ---- outer soft glow behind chip
    d_chip = sdf_rrect(x, y, 256.0, 256.0, CH_HALF, CH_HALF, CH_R)
    glow = math.exp(-max(0.0, d_chip) / 26.0) * 0.55
    col = mix(col, (0x7a, 0x4c, 0xe0), glow)

    # ---- chip body
    if d_chip <= 0.0:
        # panel gradient
        py_t = clamp((y - (256.0 - CH_HALF)) / (2.0 * CH_HALF))
        panel = mix(CHIP_PANEL_TOP, CHIP_PANEL_BOTTOM, py_t)
        # subtle inner top highlight
        hl = clamp(1.0 - (y - (256.0 - CH_HALF + BEVEL)) / 90.0) * 0.06
        panel = mix(panel, (0xff, 0xff, 0xff), hl)
        col = panel

        # border (bevel ring)
        inside = -d_chip  # distance from outer edge
        if inside <= BEVEL:
            bt = clamp((y - (256.0 - CH_HALF)) / (2.0 * CH_HALF))
            bcol = mix(BORDER_TOP, BORDER_BOTTOM, bt)
            # inner dark line separating border and panel
            if inside <= 3.0:
                bcol = CHIP_OUTLINE
            elif inside >= BEVEL - 4.0:
                bcol = mix(bcol, CHIP_OUTLINE, 0.65)
            elif inside <= 7.0:
                bcol = mix((0xff, 0xff, 0xff), bcol, 0.55)  # highlight lip
            col = bcol

            # corner accents: small bright dot at bevel corners
            for sx in (-1, 1):
                for sy in (-1, 1):
                    qx = 256.0 + sx * (CH_HALF - 14.0)
                    qy = 256.0 + sy * (CH_HALF - 14.0)
                    if math.hypot(x - qx, y - qy) <= 4.2:
                        col = (0xff, 0xff, 0xff)
        else:
            # ---- trefoil + digamma ring on the panel
            # soft warm glow
            dd = math.hypot(x - 256.0, y - 256.0)
            g1 = math.exp(-abs(dd - 88.0) / 42.0) * 0.20
            col = mix(col, (0xff, 0xc0, 0x30), g1)
            g2 = math.exp(-abs(dd - 156.0) / 16.0) * 0.16
            col = mix(col, DIGAMMA, g2)

            if digamma_ring(x, y):
                rt = clamp((y - (256.0 - 163.0)) / 326.0 * 0.4 + 0.3)
                dcol = mix(DIGAMMA, DIGAMMA_DARK, clamp((y - 150.0) / 280.0))
                # tiny bright core on ring
                if 154.0 <= dd <= 159.0:
                    dcol = mix(dcol, (0xd8, 0xff, 0xe2), 0.55)
                col = dcol

            if dd <= 30.0:
                # central disc
                col = mix(RAD_LIGHT, RAD_DARK, clamp((y - 226.0) / 60.0))
            elif wedges(x, y):
                wt = clamp((y - 128.0) / 260.0)
                col = mix(RAD_LIGHT, RAD_DARK, wt)
                # leading edge highlight
                outer = clamp((dd - 116.0) / 12.0)
                if outer > 0.0:
                    col = mix(col, (0xff, 0xff, 0xff), outer * 0.28)

        # dark inner outline at the panel edge
        if -d_chip <= BEVEL + 2.5 and -d_chip > BEVEL:
            col = mix(col, CHIP_OUTLINE, 0.9)

    elif d_chip <= 3.0:
        # crisp dark outer stroke
        col = mix(col, CHIP_OUTLINE, smoothstep(3.0, 0.0, d_chip))

    return col


def main():
    out_dir = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'publishing')
    os.makedirs(out_dir, exist_ok=True)
    out_path = os.path.join(out_dir, 'icon.png')

    # render at W, then box downsample
    big = [None] * (W * W)
    for yy in range(W):
        py = yy + 0.5
        row = yy * W
        for xx in range(W):
            big[row + xx] = shade(xx + 0.5, py)

    buf = bytearray(SIZE * SIZE * 4)
    i = 0
    for y in range(SIZE):
        y0 = y * SS
        for x in range(SIZE):
            x0 = x * SS
            r = g = b = 0.0
            for sy in range(SS):
                base = (y0 + sy) * W + x0
                for sx in range(SS):
                    c = big[base + sx]
                    r += c[0]
                    g += c[1]
                    b += c[2]
            n = SS * SS
            buf[i] = int(clamp(r / n, 0, 255))
            buf[i + 1] = int(clamp(g / n, 0, 255))
            buf[i + 2] = int(clamp(b / n, 0, 255))
            buf[i + 3] = 255
            i += 4

    write_png(out_path, SIZE, SIZE, bytes(buf))
    print('wrote', os.path.normpath(out_path))


if __name__ == '__main__':
    main()
