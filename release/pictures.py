#!/usr/bin/env python3
"""Draws the square project pictures for CurseForge out of the mods' own textures: python3 release/pictures.py"""
import os, random
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
CORE = os.path.join(HERE, '..', 'companion', 'src', 'main', 'resources', 'assets', 'craftvillecore')
FORK = os.path.join(HERE, '..', '..', 'electrical-age', 'src', 'main', 'resources', 'assets', 'eln')
SIZE = 512

def item(name, size):
    return Image.open(os.path.join(CORE, 'textures', 'items', name + '.png')).convert('RGBA').resize((size, size), Image.NEAREST)

def sky(top, bottom, stars):
    """a night sky in the game's big pixels"""
    small = Image.new('RGBA', (32, 32))
    dice = random.Random(7)
    for y in range(32):
        for x in range(32):
            small.putpixel((x, y), tuple(a + (b - a) * y // 31 for a, b in zip(top, bottom)) + (255,))
    for _ in range(stars):
        shine = dice.randint(110, 220)
        small.putpixel((dice.randrange(32), dice.randrange(32)), (shine, shine, min(255, shine + 25), 255))
    return small.resize((SIZE, SIZE), Image.NEAREST)

def put(picture, part, x, y):
    picture.alpha_composite(part, (x, y))

pack = sky((14, 16, 40), (70, 48, 92), 30)
put(pack, item('gyroscope', 384), 64, 64)
pack.save(os.path.join(HERE, 'pages', 'craftville.png'))

core = sky((24, 44, 52), (38, 84, 84), 0)
for i, name in enumerate(('eye_of_ra', 'gyroscope', 'tidal_pearl', 'moon_core')):
    put(core, item(name, 192), 48 + i % 2 * 224, 48 + i // 2 * 224)
core.save(os.path.join(HERE, 'pages', 'craftville-core.png'))
core.resize((128, 128), Image.LANCZOS).save(os.path.join(CORE, 'logo.png'))

fork = Image.new('RGBA', (SIZE, SIZE), (30, 34, 40, 255))
logo = Image.open(os.path.join(FORK, 'logo.png')).convert('RGBA')
logo = logo.resize((464, 464 * logo.height // logo.width), Image.LANCZOS)
put(fork, logo, 24, (SIZE - logo.height) // 2)
fork.save(os.path.join(HERE, 'pages', 'electrical-age.png'))
