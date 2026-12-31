"""Plays a few scenes in the real game and records the screen. Used by .github/workflows/film.yml, not by the mod."""
import socket, struct, subprocess, sys, time
from pathlib import Path

OUT = Path('film'); OUT.mkdir(exist_ok=True)
SIZE = '1280x720'


class Rcon:
    """The small remote console of a Minecraft server."""
    def __init__(self):
        self.socket = socket.create_connection(('localhost', 25575), 30); self.send(3, 'film')

    def send(self, kind, text):
        body = struct.pack('<ii', 1, kind) + text.encode() + b'\0\0'
        self.socket.sendall(struct.pack('<i', len(body)) + body)
        size = struct.unpack('<i', self.socket.recv(4))[0]; data = b''
        while len(data) < size: data += self.socket.recv(size - len(data))
        return data[8:-2].decode()


def run(*commands):
    for command in commands: print('>', command, '|', server.send(2, command), flush=True)


def photo(name):
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-f', 'x11grab', '-video_size', SIZE, '-i', ':99', '-frames:v', '1', str(OUT / f'{name}.png')])


def film(name, seconds):
    return subprocess.Popen(['ffmpeg', '-v', 'error', '-y', '-f', 'x11grab', '-framerate', '20', '-video_size', SIZE, '-i', ':99',
                             '-t', str(seconds), '-c:v', 'libx264', '-preset', 'veryfast', '-crf', '21', '-pix_fmt', 'yuv420p', str(OUT / f'{name}.mp4')])


def watch(name, seconds):
    """Keeps the player's eyes on the nearest pigeon, like anybody would after slapping one."""
    start, shots = time.time(), 0
    while time.time() - start < seconds:
        server.send(2, f'execute as YNA at YNA anchored eyes run tp YNA ~ ~ ~ facing entity {BIRD} eyes')
        if time.time() - start > shots * 3 + 1.5: photo(f'{name}-{shots}'); shots += 1
        time.sleep(0.05)


server = Rcon()
for _ in range(100):
    if 'YNA' in server.send(2, 'list'): break
    time.sleep(3)
else:
    photo('never-joined'); sys.exit('the player never joined')

BIRD = '@e[type=pettypigeon:pigeon,limit=1,sort=nearest]'
SLAP = f'execute as YNA at YNA run damage {BIRD} 0.5 minecraft:player_attack by YNA'
run('gamerule doMobSpawning false', 'gamerule doDaylightCycle false', 'gamerule sendCommandFeedback false', 'gamerule keepInventory true',
    'time set 2500', 'weather clear', 'difficulty peaceful', 'gamemode survival YNA',
    'fill -12 -61 -12 12 -61 12 minecraft:stone_bricks', 'fill -12 -61 -3 12 -61 -3 minecraft:polished_andesite',
    'fill -3 -60 7 3 -60 7 minecraft:oak_stairs[facing=south]', 'setblock -5 -60 7 minecraft:lantern', 'setblock 5 -60 7 minecraft:lantern')
time.sleep(14)

# Portraits: the camera is a spectator, so it can go down to pigeon level.
run('gamemode spectator YNA')
for name, nbt, camera in (
        ('1-calm', '{NoAI:1b,Rotation:[150f,0f]}', '1.3 -60.9 -0.8 facing 0.5 -59.65 0.5'),
        ('2-side', '{NoAI:1b,Rotation:[90f,0f]}', '0.5 -61.0 -0.9 facing 0.5 -59.65 0.5'),
        ('3-flying', '{NoAI:1b,NoGravity:1b,Rotation:[150f,0f]}', '1.7 -58.4 -1.3 facing 0.5 -57.6 0.5')):
    run(f'summon pettypigeon:pigeon 0 {-58 if "fly" in name else -60} 0 {nbt}', f'execute anchored eyes run tp YNA {camera}')
    time.sleep(5); photo(name); run('kill @e[type=pettypigeon:pigeon]', 'kill @e[type=item]'); time.sleep(1)

# The offended face, on the ground, needs a living player nearby to be angry at.
run('gamemode survival YNA', 'execute anchored eyes run tp YNA 0.5 -60 -1.0 facing 0.5 -59.6 0.5', 'summon pettypigeon:pigeon 0 -60 0 {NoAI:1b,Rotation:[170f,0f]}')
time.sleep(1); run(SLAP); time.sleep(4); photo('4-offended')
run('kill @e[type=pettypigeon:pigeon]', 'kill @e[type=item]')

# The whole joke, from the player's eyes.
run('execute anchored eyes run tp YNA 0 -60 -4 facing 0.5 -59.6 0.5', 'effect clear YNA', 'summon pettypigeon:pigeon 0 -60 0', 'summon pettypigeon:pigeon 2 -60 1', 'summon pettypigeon:pigeon -2 -60 1')
time.sleep(2); camera = film('revenge', 28); time.sleep(3); run(SLAP)
watch('5-revenge', 24)
camera.wait()

# The thief.
run('effect clear YNA', 'item replace entity YNA weapon.mainhand with minecraft:diamond_sword', 'execute anchored eyes run tp YNA 0 -60 -4 facing 0.5 -59.6 0.5', SLAP, SLAP)
camera = film('thief', 26)
watch('6-thief', 24)
camera.wait()
run(f'data get entity {BIRD}', 'stop')
