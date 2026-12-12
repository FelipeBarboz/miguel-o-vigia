"""Generate the original 64x64 pixel texture using only the Python standard library."""
from pathlib import Path
import random
import struct
import zlib
rng = random.Random(1729)
pixels = []
for y in range(64):
    row = []
    for x in range(64):
        tone = rng.randrange(12, 27)
        row.append((tone, tone + 2, tone + 4, 255))
    pixels.append(row)
# Front of the biped head: a pale cracked mask with hollow eyes.
for y in range(8, 16):
    for x in range(8, 16):
        tone = rng.randrange(155, 190)
        pixels[y][x] = (tone, tone + 4, tone - 8, 255)
for x, y in [(9,10),(10,10),(13,10),(14,10),(10,11),(13,11),(11,13),(12,13),(12,14),(15,8),(14,9)]:
    pixels[y][x] = (6, 8, 10, 255)
# The hat layer must be transparent, or it conceals the mask.
for y in range(0, 16):
    for x in range(32, 64):
        pixels[y][x] = (0, 0, 0, 0)
for y in range(21, 30):
    pixels[y][22] = (65, 70, 72, 255)
    pixels[y][25] = (47, 52, 54, 255)
def chunk(kind, data):
    return struct.pack('>I', len(data)) + kind + data + struct.pack('>I', zlib.crc32(kind + data))
raw = b''.join(b'\0' + bytes(v for pixel in row for v in pixel) for row in pixels)
output = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/ovigia/textures/entity/vigia.png'
output.parent.mkdir(parents=True, exist_ok=True)
output.write_bytes(b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB',64,64,8,6,0,0,0)) + chunk(b'IDAT', zlib.compress(raw)) + chunk(b'IEND', b''))
