#!/usr/bin/env python3
"""Generate the Molten Realm textures without third-party libraries.

The rest of the project's texture tooling uses Pillow, but this script is
deliberately dependency-free: it writes RGBA PNGs with zlib so it can run in a
minimal build environment. Output is deterministic (fixed seeds), matching the
project's "textures are reproducible" rule.
"""
import math
import os
import struct
import zlib

ROOT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "hotsteel", "textures")


def write_png(path, width, height, rows):
    raw = b"".join(b"\x00" + bytes(channel for px in row for channel in px) for row in rows)

    def chunk(typ, data):
        out = struct.pack(">I", len(data)) + typ + data
        return out + struct.pack(">I", zlib.crc32(typ + data) & 0xFFFFFFFF)

    png = b"\x89PNG\r\n\x1a\n"
    png += chunk(b"IHDR", struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0))
    png += chunk(b"IDAT", zlib.compress(raw, 9))
    png += chunk(b"IEND", b"")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as fh:
        fh.write(png)


def noise(x, y, seed):
    n = (x * 374761393 + y * 668265263 + seed * 1442695041) & 0xFFFFFFFF
    n = ((n ^ (n >> 13)) * 1274126177) & 0xFFFFFFFF
    return ((n ^ (n >> 16)) & 0xFFFF) / 65535.0


def mix(a, b, t):
    t = max(0.0, min(1.0, t))
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def block_texture(name, base, accent, crack_chance, seed, glow=0.0):
    rows = []
    for y in range(16):
        row = []
        for x in range(16):
            n = noise(x, y, seed)
            shade = 0.82 + n * 0.30
            col = tuple(max(0, min(255, int(c * shade))) for c in base)
            # Cracks / embers.
            if noise(x * 3 + 1, y * 3 + 7, seed + 11) > 1.0 - crack_chance:
                col = mix(col, accent, 0.65 + noise(x, y, seed + 3) * 0.35)
            # A few dark pits.
            if noise(x + 31, y + 17, seed + 5) > 0.93:
                col = mix(col, (8, 6, 6), 0.7)
            row.append((col[0], col[1], col[2], 255))
        rows.append(row)
    return rows


def ore_texture(seed):
    rows = block_texture("molten_shard_ore", (26, 20, 20), (120, 42, 18), 0.16, seed)
    shards = [(3, 4), (4, 4), (10, 3), (11, 3), (6, 9), (7, 9), (7, 10), (12, 11), (2, 12), (9, 13)]
    for i, (x, y) in enumerate(shards):
        glow = (255, 190, 80) if i % 3 else (255, 110, 30)
        for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1)):
            px, py = x + dx, y + dy
            if 0 <= px < 16 and 0 <= py < 16:
                rows[py][px] = (glow[0], glow[1], glow[2], 255)
    return rows


def ember_leaves(seed):
    rows = []
    for y in range(16):
        row = []
        for x in range(16):
            n = noise(x, y, seed)
            if n < 0.18:
                row.append((16, 5, 5, 255))
                continue
            col = mix((42, 8, 8), (96, 22, 8), n)
            if noise(x * 2 + 9, y * 2 + 3, seed + 2) > 0.86:
                col = mix(col, (255, 120, 30), 0.75)
            elif noise(x + 5, y + 21, seed + 4) > 0.90:
                col = mix(col, (255, 200, 90), 0.6)
            row.append((col[0], col[1], col[2], 255))
        rows.append(row)
    return rows


def ember_log(seed):
    side = []
    for y in range(16):
        row = []
        for x in range(16):
            n = noise(x // 2, y, seed)
            col = mix((26, 12, 9), (78, 34, 18), n)
            if x % 5 == 2 and noise(x, y, seed + 7) > 0.35:
                col = mix(col, (200, 70, 20), 0.55)
            if noise(x + 41, y + 13, seed + 3) > 0.94:
                col = mix(col, (255, 150, 50), 0.8)
            row.append((col[0], col[1], col[2], 255))
        side.append(row)
    top = []
    for y in range(16):
        row = []
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            r = math.hypot(dx, dy)
            ring = 0.5 + 0.5 * math.sin(r * 2.6 + noise(x, y, seed + 9) * 1.2)
            col = mix((34, 16, 10), (110, 44, 18), ring)
            if r > 6.7:
                col = mix(col, (20, 10, 8), 0.7)
            if noise(x + 3, y + 29, seed + 1) > 0.9:
                col = mix(col, (255, 120, 40), 0.6)
            row.append((col[0], col[1], col[2], 255))
        top.append(row)
    return side, top


def portal_texture():
    frames = 32
    rows = []
    for f in range(frames):
        for y in range(16):
            row = []
            for x in range(16):
                dx, dy = x - 7.5, y - 7.5
                r = math.hypot(dx, dy)
                a = math.atan2(dy, dx)
                v = 0.5 + 0.5 * math.sin(r * 1.45 - f * 0.36 + a * 2.0)
                v = v ** 1.4
                col = mix((46, 6, 4), (255, 104, 16), v)
                if r < 1.8:
                    col = mix(col, (255, 220, 140), 0.55)
                if noise(x + f * 7, y + f * 13, 71) > 0.93:
                    col = mix(col, (255, 230, 160), 0.8)
                row.append((col[0], col[1], col[2], 255))
            rows.append(row)
    return rows


def igniter_texture():
    rows = [[(0, 0, 0, 0) for _ in range(16)] for _ in range(16)]
    # Shaft.
    for y in range(5, 14):
        for x in range(7, 9):
            c = mix((44, 40, 38), (110, 96, 82), noise(x, y, 13))
            rows[y][x] = (c[0], c[1], c[2], 255)
    # Bow (ring head).
    for y in range(1, 7):
        for x in range(4, 12):
            dx, dy = x - 7.5, y - 3.5
            r = math.hypot(dx, dy)
            if 2.1 <= r <= 3.6:
                c = mix((70, 62, 56), (255, 120, 30), noise(x, y, 17) * 0.8 + 0.2)
                rows[y][x] = (c[0], c[1], c[2], 255)
    # Glowing core in the ring.
    for y in range(2, 6):
        for x in range(6, 10):
            dx, dy = x - 7.5, y - 3.5
            if math.hypot(dx, dy) <= 1.9:
                rows[y][x] = (255, 190, 70, 255)
    # Teeth.
    for x in range(9, 13):
        rows[13][x] = (90, 78, 68, 255)
        rows[12][x] = (70, 60, 52, 255)
    return rows


def main():
    block = os.path.join(ROOT, "block")
    item = os.path.join(ROOT, "item")
    write_png(os.path.join(block, "molten_slag.png"), 16, 16,
              block_texture("molten_slag", (30, 24, 24), (190, 60, 18), 0.10, 101))
    write_png(os.path.join(block, "ash_block.png"), 16, 16,
              block_texture("ash_block", (104, 96, 88), (60, 54, 48), 0.05, 202))
    write_png(os.path.join(block, "molten_shard_ore.png"), 16, 16, ore_texture(303))
    side, top = ember_log(404)
    write_png(os.path.join(block, "ember_log.png"), 16, 16, side)
    write_png(os.path.join(block, "ember_log_top.png"), 16, 16, top)
    write_png(os.path.join(block, "ember_leaves.png"), 16, 16, ember_leaves(505))
    write_png(os.path.join(block, "molten_portal.png"), 16, 512, portal_texture())
    write_png(os.path.join(item, "molten_portal_igniter.png"), 16, 16, igniter_texture())

    with open(os.path.join(block, "molten_portal.png.mcmeta"), "w") as fh:
        fh.write('{\n  "animation": {}\n}\n')
    print("wrote Molten Realm textures to", ROOT)


if __name__ == "__main__":
    main()
