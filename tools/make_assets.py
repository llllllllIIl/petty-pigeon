"""Draws and writes every asset of the mod: model, animations, textures, sounds, texts and data.

Run it from the project folder:  python tools/make_assets.py   (needs pillow, numpy and ffmpeg)
The model and the animations are normal Bedrock files, so they also open in Blockbench.
"""
import gzip, json, math, random, struct, subprocess, tempfile
from pathlib import Path
import numpy as np
from PIL import Image

RES = Path('common/src/main/resources')
ASSETS, DATA = RES / 'assets/pettypigeon', RES / 'data/pettypigeon'
random.seed(7)


def save(path, content):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(content, indent=2, ensure_ascii=False) + '\n', encoding='utf-8', newline='\n')


# ---------------------------------------------------------------- model
# name: (parent, pivot, rotation, [(cube origin, cube size, texture corner)])
BONES = {
    'body':       (None,   [0, 5, 0],      None,      [([-2.5, 3, -4], [5, 5, 8], (0, 0))]),
    'tail':       ('body', [0, 7, 4],      [8, 0, 0], [([-2, 6, 3.5], [4, 1, 5], (28, 13))]),
    'neck':       ('body', [0, 6.5, -2.5], None,      [([-1.5, 6, -5], [3, 4, 3], (16, 13))]),
    'head':       ('neck', [0, 9.5, -3.5], None,      [([-2, 9, -6], [4, 4, 4], (0, 13)), ([-0.5, 10, -8], [1, 1, 2], (46, 13))]),
    'loot':       ('head', [0, 9.5, -8.5], None,      []),
    'left_wing':  ('body', [2.5, 8, -2],   None,      [([2.5, 4, -3], [1, 4, 8], (26, 0))]),
    'right_wing': ('body', [-2.5, 8, -2],  None,      [([-3.5, 4, -3], [1, 4, 8], (44, 0))]),
    'left_open':  ('body', [2.5, 7.5, 0],  None,      [([2.5, 7, -3], [9, 1, 6], (0, 21))]),
    'right_open': ('body', [-2.5, 7.5, 0], None,      [([-11.5, 7, -3], [9, 1, 6], (30, 21))]),
    'left_leg':   (None,   [1.25, 3.5, 0.5], None,    [([0.75, 0, 0], [1, 3, 1], (52, 13)), ([0.25, 0, -1.5], [2, 0, 3], (46, 17))]),
    'right_leg':  (None,   [-1.25, 3.5, 0.5], None,   [([-1.75, 0, 0], [1, 3, 1], (52, 13)), ([-2.25, 0, -1.5], [2, 0, 3], (46, 17))]),
}


def model():
    bones = []
    for name, (parent, pivot, rotation, cubes) in BONES.items():
        bone = {'name': name, 'pivot': pivot}
        if parent: bone['parent'] = parent
        if rotation: bone['rotation'] = rotation
        if cubes: bone['cubes'] = [{'origin': o, 'size': s, 'uv': list(uv)} for o, s, uv in cubes]
        bones.append(bone)
    save(ASSETS / 'geo/entity/pigeon.geo.json', {'format_version': '1.12.0', 'minecraft:geometry': [{
        'description': {'identifier': 'geometry.pigeon', 'texture_width': 64, 'texture_height': 32,
                        'visible_bounds_width': 2, 'visible_bounds_height': 1.5, 'visible_bounds_offset': [0, 0.5, 0]},
        'bones': bones}]})


# ---------------------------------------------------------------- animations
def animations():
    hide, show = [0, 0, 0], [1, 1, 1]
    folded = {'left_open': {'scale': hide}, 'right_open': {'scale': hide}}
    open_wings = {'left_wing': {'scale': hide}, 'right_wing': {'scale': hide}}
    keys = lambda *pairs: {f'{t:.2f}': {'vector': v} for t, v in pairs}

    def animation(length, bones, loop=True):
        return {'loop': loop, 'animation_length': length, 'bones': bones}

    save(ASSETS / 'animations/entity/pigeon.animation.json', {'format_version': '1.8.0', 'animations': {
        # Quick little looks around, like the ones in every Italian square.
        'idle': animation(3, folded | {
            'head': {'rotation': keys((0, [0, 0, 0]), (0.9, [0, 0, 0]), (1.0, [0, 38, 0]), (1.7, [0, 38, 8]), (1.8, [0, -30, 0]), (2.6, [0, -30, 0]), (2.7, [0, 0, 0]), (3, [0, 0, 0]))},
            'body': {'scale': keys((0, show), (1.5, [1.03, 1.03, 1]), (3, show))}}),
        # Pigeons keep the head still and let the body catch up: that is the famous bob.
        'walk': animation(0.5, folded | {
            'neck': {'position': keys((0, [0, 0, -0.9]), (0.2, [0, 0, 0.7]), (0.25, [0, 0, -0.9]), (0.45, [0, 0, 0.7]), (0.5, [0, 0, -0.9]))},
            'left_leg': {'rotation': keys((0, [32, 0, 0]), (0.25, [-32, 0, 0]), (0.5, [32, 0, 0]))},
            'right_leg': {'rotation': keys((0, [-32, 0, 0]), (0.25, [32, 0, 0]), (0.5, [-32, 0, 0]))}}),
        'fly': animation(0.4, open_wings | {
            'left_open': {'rotation': keys((0, [0, 0, 42]), (0.2, [0, 0, -34]), (0.4, [0, 0, 42]))},
            'right_open': {'rotation': keys((0, [0, 0, -42]), (0.2, [0, 0, 34]), (0.4, [0, 0, -42]))},
            'body': {'position': keys((0, [0, -0.5, 0]), (0.2, [0, 0.5, 0]), (0.4, [0, -0.5, 0]))},
            'left_leg': {'rotation': [68, 0, 0]}, 'right_leg': {'rotation': [68, 0, 0]}, 'tail': {'rotation': [-14, 0, 0]}}),
        # Offended: chest out, stare, stomp.
        'huff': animation(1.6, folded | {
            'body': {'rotation': [-14, 0, 0], 'scale': keys((0, [1.12, 1.08, 1.05]), (0.4, [1.26, 1.16, 1.08]), (0.8, [1.12, 1.08, 1.05]), (1.6, [1.12, 1.08, 1.05]))},
            'head': {'rotation': [20, 0, 0]},
            'left_wing': {'rotation': [0, -10, 16]}, 'right_wing': {'rotation': [0, 10, -16]},
            'right_leg': {'rotation': keys((0, [0, 0, 0]), (0.9, [0, 0, 0]), (1.05, [-45, 0, 0]), (1.15, [0, 0, 0]), (1.3, [-45, 0, 0]), (1.4, [0, 0, 0]), (1.6, [0, 0, 0]))}}),
        'peck': animation(0.8, {
            'body': {'rotation': keys((0, [0, 0, 0]), (0.15, [30, 0, 0]), (0.7, [30, 0, 0]), (0.8, [0, 0, 0]))},
            'neck': {'rotation': keys((0, [0, 0, 0]), (0.2, [55, 0, 0]), (0.35, [20, 0, 0]), (0.5, [55, 0, 0]), (0.65, [20, 0, 0]), (0.8, [0, 0, 0]))}}, loop=False),
    }})


# ---------------------------------------------------------------- textures
SCALE = 2  # two texture pixels for every model pixel: enough for an offended look


def rgb(code): return tuple(int(code[i:i + 2], 16) for i in (1, 3, 5))


GREY, LIGHT, WING, BAR, TIP = map(rgb, ('#8d99a6', '#a9b3bd', '#a2acb7', '#3a4049', '#4b535e'))
HEAD, GREEN, PURPLE, WHITE, BEAK, LEG = map(rgb, ('#5d6a78', '#3f8067', '#74517f', '#ece7dd', '#33343a', '#cf5a6c'))


class Skin:
    def __init__(self): self.image = Image.new('RGBA', (64 * SCALE, 32 * SCALE))

    def face(self, bone, side, cube=0):
        (w, h, d), (u, v) = BONES[bone][3][cube][1:]
        x, y, fw, fh = {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h),
                        'front': (u + d, v + d, w, h), 'left': (u + d + w, v + d, d, h), 'back': (u + 2 * d + w, v + d, w, h)}[side]
        return [int(n * SCALE) for n in (x, y, fw, fh)]

    def paint(self, bone, sides, colour, cube=0):
        """colour(x, y, width, height) gives the colour of one pixel. A little noise makes it look like feathers."""
        for side in sides:
            x0, y0, w, h = self.face(bone, side, cube)
            for y in range(h):
                for x in range(w):
                    c, n = colour(x, y, w, h), random.randint(-6, 6)
                    if c: self.image.putpixel((x0 + x, y0 + y), tuple(max(0, min(255, k + n)) for k in c) + (255,))

    def dots(self, bone, side, pixels, colour):
        x0, y0, w, h = self.face(bone, side)
        for x, y in pixels: self.image.putpixel((x0 + (x if x >= 0 else w + x), y0 + y), colour + (255,))


ALL = ('top', 'bottom', 'left', 'right', 'front', 'back')


def pigeon(grumpy):
    skin = Skin()
    skin.paint('body', ALL, lambda x, y, w, h: LIGHT if y > h * 0.7 else GREY)
    skin.paint('body', ('front',), lambda x, y, w, h: PURPLE if y < h * 0.35 else GREY)
    skin.paint('neck', ALL, lambda x, y, w, h: GREEN if (y + x // 2) % 5 < 3 else PURPLE)
    skin.paint('head', ALL, lambda x, y, w, h: HEAD)
    skin.paint('head', ALL, lambda x, y, w, h: BEAK, cube=1)
    skin.paint('tail', ALL, lambda x, y, w, h: GREY)
    skin.paint('tail', ('top', 'bottom'), lambda x, y, w, h: TIP if y > h * 0.65 else GREY)
    skin.paint('left_leg', ALL, lambda x, y, w, h: LEG)
    skin.paint('left_leg', ('top', 'bottom'), lambda x, y, w, h: LEG if x % 2 == 0 or y > 3 else None, cube=1)
    # The two dark stripes of a city pigeon run across the back half of the wing.
    for bone, side, back in (('left_wing', 'left', 1), ('right_wing', 'right', 0)):
        skin.paint(bone, ALL, lambda x, y, w, h: WING)
        skin.paint(bone, (side,), lambda x, y, w, h, b=back: BAR if (x if b else w - 1 - x) in (8, 9, 12, 13) and y > 1 else WING)
    for bone, outer in (('left_open', 1), ('right_open', 0)):
        skin.paint(bone, ALL, lambda x, y, w, h, o=outer: TIP if (x if o else w - 1 - x) > w * 0.72 else BAR if y > h * 0.6 and y % 4 < 2 else WING)
    # Face. The head is 8 by 8 pixels: the eyes sit on the sides, the white cere above the beak.
    skin.dots('head', 'front', [(3, 4), (4, 4), (3, 3), (4, 3)], WHITE)
    iris = rgb('#e8232a') if grumpy else rgb('#ee8130')
    for side, front in (('left', 1), ('right', -1)):
        at = lambda x, y: ((x if front == 1 else -1 - x), y)
        skin.dots('head', side, [at(x, y) for x in (1, 2, 3) for y in (2, 3, 4)], iris)
        skin.dots('head', side, [at(2, 3)], (15, 15, 18))
        if grumpy: skin.dots('head', side, [at(0, 3), at(1, 2), at(2, 2), at(3, 1), at(4, 1)], (20, 20, 24))
    if grumpy: skin.dots('head', 'front', [(0, 1), (1, 2), (2, 2), (-1, 1), (-2, 2), (-3, 2)], (20, 20, 24))
    return skin.image


def blob(size, cell, drops, spots=((0.52, 0.42, 0.075), (0.38, 0.56, 0.05))):
    """A splat made of circles, on a grid, so that it still looks like Minecraft."""
    n = size // cell
    image = Image.new('RGBA', (n, n))
    for y in range(n):
        for x in range(n):
            depth = max(r - math.hypot(x / n - cx, (y / n - cy) * squeeze) for cx, cy, r, squeeze in drops)
            if depth > 0:
                dark = any(math.hypot(x / n - cx, y / n - cy) < r for cx, cy, r in spots)
                shade = 96 if dark else 236 if depth > 0.03 else 205
                image.putpixel((x, y), (shade, shade - 3, shade - 14 if not dark else shade - 22, 255))
    return image.resize((size, size), Image.NEAREST)


def textures():
    folder = ASSETS / 'textures'
    for name in ('entity', 'item', 'mob_effect', 'misc'): (folder / name).mkdir(parents=True, exist_ok=True)
    pigeon(False).save(folder / 'entity/pigeon.png')
    pigeon(True).save(folder / 'entity/pigeon_grumpy.png')
    small = [(0.5, 0.5, 0.27, 1), (0.28, 0.33, 0.12, 1), (0.74, 0.30, 0.10, 1), (0.72, 0.72, 0.13, 1), (0.25, 0.72, 0.09, 1)]
    blob(16, 1, small).save(folder / 'item/dropping.png')
    blob(18, 1, small).save(folder / 'mob_effect/splattered.png')
    # On the screen: one big hit off centre, uneven lobes, a few drips (squeeze below 1 stretches a circle downwards) and splashes.
    # Everything ends at 0.66 of the height, so the text below stays readable.
    big = [(0.47, 0.30, 0.20, 1), (0.30, 0.25, 0.10, 1), (0.64, 0.24, 0.13, 1), (0.70, 0.36, 0.09, 1), (0.34, 0.40, 0.09, 1), (0.56, 0.12, 0.08, 1)]
    big += [(0.33, 0.44, 0.040, 0.24), (0.45, 0.46, 0.048, 0.26), (0.58, 0.42, 0.034, 0.20), (0.69, 0.42, 0.040, 0.30)]
    for i in range(16):
        angle, reach = i * 0.4 + random.uniform(-0.15, 0.15), random.uniform(0.85, 1.35)
        big.append((0.5 + 0.36 * math.cos(angle) * reach, 0.31 + 0.24 * math.sin(angle) * reach, random.uniform(0.010, 0.030), 1))
    blob(256, 4, big, ((0.55, 0.20, 0.050), (0.50, 0.24, 0.045), (0.45, 0.29, 0.038), (0.42, 0.35, 0.026), (0.41, 0.41, 0.014))).save(folder / 'misc/splat.png')


# ---------------------------------------------------------------- sounds
def sound(name, samples):
    path = ASSETS / f'sounds/{name}.ogg'
    path.parent.mkdir(parents=True, exist_ok=True)
    pcm = (np.clip(samples / np.abs(samples).max() * 0.8, -1, 1) * 32767).astype('<i2').tobytes()
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-f', 's16le', '-ar', '44100', '-ac', '1', '-i', '-', '-c:a', 'libvorbis',
                    '-q:a', '4', '-map_metadata', '-1', '-fflags', '+bitexact', '-flags:a', '+bitexact', str(path)], input=pcm, check=True)


def note(start_hz, end_hz, seconds, roll):
    """One 'hoo': a soft tone that glides, with the quick rolling 'rrr' that pigeons do in their throat."""
    t = np.arange(int(44100 * seconds)) / 44100
    phase = 2 * np.pi * np.cumsum(np.linspace(start_hz, end_hz, t.size)) / 44100
    tone = np.sin(phase) + 0.28 * np.sin(2 * phase) + 0.08 * np.sin(3 * phase)
    return tone * np.sin(np.pi * t / seconds) ** 0.6 * (1 - 0.55 * (0.5 + 0.5 * np.sin(2 * np.pi * roll * t)))


def sounds():
    gap = lambda s: np.zeros(int(44100 * s))
    sound('coo1', np.concatenate([note(330, 390, 0.22, 26), gap(0.04), note(400, 470, 0.42, 28), gap(0.05), note(380, 310, 0.35, 24)]))
    sound('coo2', np.concatenate([note(350, 420, 0.3, 27), gap(0.05), note(430, 350, 0.5, 25)]))
    sound('grumble', np.concatenate([note(250, 300, 0.16, 38), gap(0.03), note(290, 330, 0.16, 40), gap(0.03), note(330, 210, 0.42, 36)]))
    noise, t = np.random.default_rng(3).normal(size=int(44100 * 0.28)), np.arange(int(44100 * 0.28)) / 44100
    wet = np.convolve(noise, np.ones(14) / 14, 'same') * np.exp(-t * 22) + 0.5 * np.sin(2 * np.pi * (170 - 280 * t) * t) * np.exp(-t * 16)
    sound('splat', wet)
    entry = lambda key, *files: {'subtitle': f'subtitles.pettypigeon.{key}', 'sounds': [f'pettypigeon:{f}' for f in files]}
    save(ASSETS / 'sounds.json', {'coo': entry('coo', 'coo1', 'coo2'), 'grumble': entry('grumble', 'grumble'), 'splat': entry('splat', 'splat')})


# ---------------------------------------------------------------- texts
TEXTS = {  # key: (English, Italian)
    'entity.pettypigeon.pigeon': ('Pigeon', 'Piccione'),
    'entity.pettypigeon.dropping': ('Pigeon Dropping', 'Cacca di piccione'),
    'item.pettypigeon.dropping': ('Pigeon Dropping', 'Cacca di piccione'),
    'item.pettypigeon.pigeon_spawn_egg': ('Pigeon Spawn Egg', 'Uovo generatore di piccione'),
    'effect.pettypigeon.splattered': ('Splattered', 'Centrato in pieno'),
    'subtitles.pettypigeon.coo': ('Pigeon coos', 'Piccione tuba'),
    'subtitles.pettypigeon.grumble': ('Pigeon takes it personally', 'Piccione se la prende'),
    'subtitles.pettypigeon.splat': ('Splat', 'Splat'),
    'message.pettypigeon.splat.0': ("They say it's good luck.", 'Dicono che porti fortuna.'),
    'message.pettypigeon.splat.1': ('The pigeon says it was an accident. It is lying.', 'Il piccione dice che è stato un incidente. Mente.'),
    'message.pettypigeon.splat.2': ('You know what you did.', 'Tu lo sai cosa hai fatto.'),
    'message.pettypigeon.splat.3': ('Wind, distance, angle: textbook work.', 'Vento, distanza, angolo: un lavoro da manuale.'),
    'message.pettypigeon.splat.4': ('It had been holding that in since Tuesday.', 'La teneva da martedì.'),
    'message.pettypigeon.splat.5': ('Your complaint has been received. This was the answer.', 'Il suo reclamo è stato ricevuto. Questa era la risposta.'),
    'message.pettypigeon.splat.6': ('A hat would have helped.', 'Un cappello avrebbe aiutato.'),
    'message.pettypigeon.splat.7': ('The other pigeons are applauding.', 'Gli altri piccioni applaudono.'),
    'message.pettypigeon.stolen': ('The pigeon took your %s. It accepts payment in bread.', 'Il piccione ti ha preso: %s. Accetta pagamenti in pane.'),
    'message.pettypigeon.gift': ('The pigeon brought you a present. Act surprised.', 'Il piccione ti ha portato un regalo. Fingi sorpresa.'),
    'message.pettypigeon.fed.friend': ('You have a friend. It has fleas.', 'Hai un amico. Ha le pulci.'),
    'message.pettypigeon.fed.indifferent': ('It eats. It does not say thank you.', 'Mangia. Non ringrazia.'),
    'message.pettypigeon.fed.offended': ('It eats the bread and stays offended.', 'Mangia il pane e resta offeso.'),
    'message.pettypigeon.fed.sworn_enemy': ('It eats while looking you in the eyes. This changes nothing.', 'Mangia guardandoti negli occhi. Non cambia niente.'),
}


# ---------------------------------------------------------------- data
def data():
    save(ASSETS / 'lang/en_us.json', {k: v[0] for k, v in TEXTS.items()})
    save(ASSETS / 'lang/it_it.json', {k: v[1] for k, v in TEXTS.items()})
    save(ASSETS / 'models/item/dropping.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'pettypigeon:item/dropping'}})
    save(ASSETS / 'models/item/pigeon_spawn_egg.json', {'parent': 'minecraft:item/template_spawn_egg'})
    save(DATA / 'tags/item/pigeon_food.json', {'values': [f'minecraft:{i}' for i in ('bread', 'wheat_seeds', 'melon_seeds', 'pumpkin_seeds', 'beetroot_seeds', 'cookie')]})
    save(DATA / 'tags/worldgen/biome/has_pigeons.json', {'values': [f'minecraft:{b}' for b in ('plains', 'sunflower_plains', 'savanna', 'meadow', 'cherry_grove')]})
    save(DATA / 'neoforge/biome_modifier/pigeon_spawns.json', {'type': 'neoforge:add_spawns', 'biomes': '#pettypigeon:has_pigeons',
         'spawners': {'type': 'pettypigeon:pigeon', 'weight': 8, 'minCount': 3, 'maxCount': 6}})
    item = lambda name, weight: {'type': 'minecraft:item', 'name': name, 'weight': weight}
    save(DATA / 'loot_table/entities/pigeon.json', {'type': 'minecraft:entity', 'pools': [{'rolls': 1, 'entries': [
         item('minecraft:feather', 1) | {'functions': [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 2}}]}]}]})
    save(DATA / 'loot_table/gameplay/pigeon_gift.json', {'type': 'minecraft:gift', 'pools': [{'rolls': 1, 'entries': [
         item('minecraft:feather', 20), item('minecraft:stick', 20), item('pettypigeon:dropping', 15), item('minecraft:string', 12), item('minecraft:stone_button', 12),
         item('minecraft:iron_nugget', 10), item('minecraft:gold_nugget', 6), item('minecraft:emerald', 1)]}]})
    test_room()


def test_room():
    """An empty 9x10x9 room with a stone floor, in Minecraft's own structure format, for the in-game tests."""
    text = lambda s: struct.pack('>H', len(s)) + s.encode()
    tag = lambda kind, name, payload: bytes([kind]) + text(name) + payload
    ints = lambda *v: bytes([3]) + struct.pack('>i', len(v)) + b''.join(struct.pack('>i', n) for n in v)
    listed = lambda items: (bytes([10]) if items else bytes([0])) + struct.pack('>i', len(items)) + b''.join(i + b'\0' for i in items)
    floor = [tag(9, 'pos', ints(x, 0, z)) + tag(3, 'state', struct.pack('>i', 0)) for x in range(9) for z in range(9)]
    root = tag(3, 'DataVersion', struct.pack('>i', 3955)) + tag(9, 'size', ints(9, 10, 9)) + tag(9, 'palette', listed([tag(8, 'Name', text('minecraft:stone'))]))
    root += tag(9, 'blocks', listed(floor)) + tag(9, 'entities', listed([]))
    path = DATA / 'structure/test_room.nbt'
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(gzip.compress(tag(10, '', root + b'\0'), mtime=0))


if __name__ == '__main__':
    for step in (model, animations, textures, sounds, data): step()
    print('done')
