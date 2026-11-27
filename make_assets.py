"""Regenerates the 3D models, textures, icons and sounds.  Run from the project root:
   python3 tools/make_assets.py      (needs numpy, Pillow and ffmpeg)"""
import math, os, random, subprocess, wave
import numpy as np
from PIL import Image, ImageDraw

random.seed(7)
A = "src/main/resources/assets/tractorsub"
CLIENT = "src/client/java/com/tractorsub/client"

COL = {"red": (190, 38, 32), "dred": (122, 24, 22), "tyre": (36, 36, 38), "hub": (240, 190, 30),
       "metal": (120, 126, 132), "dmetal": (66, 70, 76), "seat": (60, 40, 28), "yellow": (238, 184, 26),
       "dyellow": (180, 128, 16), "glass": (130, 205, 232), "light": (255, 246, 185)}

# part = (name, pivot, [boxes], extra)   box = (x, y, z, w, h, d, colour, decoration)
# Model units: 16 = one block, y points DOWN, ground is y=24, front is -z.
def wheel(name, x, y, z, size):
    w, big, small, mid, hub = size
    return (name, (x, y, z), [
        (-w/2, -big/2, -small/2, w, big, small, "tyre", "tread"),
        (-w/2+.05, -small/2, -big/2, w-.1, small, big, "tyre", "tread"),
        (-w/2+.1, -mid/2, -mid/2, w-.2, mid, mid, "tyre", "tread"),
        (-w/2-.3, -hub/2, -hub/2, w+.6, hub, hub, "hub", "bolt")])

TRACTOR = [
    ("chassis", (0, 0, 0), [(-6, 13, -14, 12, 5, 28, "dmetal", None)]),
    ("hood", (0, 0, 0), [(-5, 5, -15, 10, 8, 12, "red", "grille")]),
    ("exhaust", (0, 0, 0), [(2, -4, -10, 2, 9, 2, "dmetal", None), (1.5, -5, -10.5, 3, 2, 3, "tyre", None)]),
    ("lights", (0, 0, 0), [(-4, 6, -15.6, 2, 2, 1, "light", None), (2, 6, -15.6, 2, 2, 1, "light", None)]),
    ("seat", (0, 0, 0), [(-4, 9, 2, 8, 4, 7, "seat", None), (-4, 1, 9, 8, 12, 2, "seat", None)]),
    ("steering", (0, 0, 0), [(-.5, 7, -3, 1, 6, 1, "metal", None), (-3, 6, -4, 6, 1, 3, "tyre", None)]),
    ("fender_left", (0, 0, 0), [(6, 6, 1, 8, 2, 14, "red", None), (6, 8, 13, 1, 6, 2, "dred", None)]),
    ("fender_right", (0, 0, 0), [(-14, 6, 1, 8, 2, 14, "red", None), (-7, 8, 13, 1, 6, 2, "dred", None)]),
    wheel("rear_left", 10, 17, 8, (5, 14, 8, 12, 6)),
    wheel("rear_right", -10, 17, 8, (5, 14, 8, 12, 6)),
    wheel("front_left", 8, 19, -10, (4, 10, 6, 8.6, 4)),
    wheel("front_right", -8, 19, -10, (4, 10, 6, 8.6, 4)),
]

SUB = [
    ("hull", (0, 0, 0), [(-8, 7, -13, 16, 13, 27, "yellow", "portholes")]),
    ("nose", (0, 0, 0), [(-6, 9, -17, 12, 9, 4, "yellow", None), (-3, 11, -19, 6, 5, 2, "dyellow", None)]),
    ("tail", (0, 0, 0), [(-5, 9, 14, 10, 9, 5, "dyellow", None), (-.5, 2, 14, 1, 7, 5, "red", None),
                         (-1, 12.5, 19, 2, 2, 3, "dmetal", None)]),
    ("seat", (0, 0, 0), [(-4, 6, -3, 8, 1, 7, "seat", None)]),
    ("windshield", (0, 0, 0), [(-5, 1, -8, 10, 6, 1, "glass", "frame"), (-6, 5, -9, 12, 2, 2, "dyellow", None)]),
    ("tower", (0, 0, 0), [(-4, 0, 6, 8, 7, 6, "yellow", "frame"), (-1, -8, 8, 2, 8, 2, "metal", None),
                          (-1, -8, 6, 2, 2, 2, "dmetal", None)]),
    ("lights", (0, 0, 0), [(-5, 10, -17.6, 2, 2, 1, "light", None), (3, 10, -17.6, 2, 2, 1, "light", None)]),
    ("propeller", (0, 13.5, 21), [(-7, -1.5, 0, 14, 3, 1, "metal", None), (-1.5, -7, .05, 3, 14, 1, "metal", None)]),
    wheel("rear_left", 10, 20, 8, (3, 8, 4, 6.6, 3)),
    wheel("rear_right", -10, 20, 8, (3, 8, 4, 6.6, 3)),
    wheel("front_left", 10, 20, -8, (3, 8, 4, 6.6, 3)),
    wheel("front_right", -10, 20, -8, (3, 8, 4, 6.6, 3)),
]

def faces(u, v, w, h, d):
    """Minecraft box UV layout: name -> rectangle."""
    return {"up": (u+d, v, w, d), "down": (u+d+w, v, w, d), "side1": (u, v+d, d, h),
            "front": (u+d, v+d, w, h), "side2": (u+d+w, v+d, d, h), "back": (u+2*d+w, v+d, w, h)}

def pack(parts, width=256):
    x = y = row = 0; out = []
    for p in parts:
        for b in p[2]:
            w, h, d = b[3:6]
            bw, bh = math.ceil(2*(w+d)), math.ceil(h+d)
            if x + bw > width: x, y, row = 0, y+row+1, 0
            out.append((x, y)); x += bw+1; row = max(row, bh)
    height = 64
    while height < y+row: height *= 2
    return out, width, height

def texture(parts, uvs, W, H, path):
    img = Image.new("RGBA", (W, H), (0, 0, 0, 0)); px = img.load()
    boxes = [b for p in parts for b in p[2]]
    for (u, v), b in zip(uvs, boxes):
        w, h, d, colour, deco = b[3:]
        for name, (fx, fy, fw, fh) in faces(u, v, w, h, d).items():
            x0, y0, x1, y1 = int(fx), int(fy), math.ceil(fx+fw), math.ceil(fy+fh)
            shade = {"up": 1.12, "down": .7}.get(name, 1.0)
            for y in range(y0, min(y1, H)):
                for x in range(x0, min(x1, W)):
                    i, j = x-x0, y-y0; n = x1-x0; m = y1-y0
                    c = COL[colour]; k = shade * random.uniform(.93, 1.05)
                    if i in (0, n-1) or j in (0, m-1): k *= .82
                    if deco == "tread" and (i+j) % 4 == 0: k *= 1.6
                    if deco == "bolt" and (i in (1, n-2)) and (j in (1, m-2)): c = COL["dmetal"]
                    if deco == "grille" and name == "front" and 3 <= j < m-1 and j % 2 and 1 < i < n-2: c = COL["tyre"]
                    if deco == "grille" and name.startswith("side") and 2 <= i < 8 and 2 <= j < m-2 and i % 2: c = COL["dred"]
                    if deco == "portholes" and name.startswith("side"):
                        for cx in (6, 13.5, 21):
                            r = math.hypot(i+.5-cx, j+.5-5.5)
                            if r < 2.3: c = COL["glass"]
                            elif r < 3.4: c = COL["dmetal"]
                        if j == m-3: c = COL["red"]
                    if deco == "frame" and colour == "glass" and 1 < i < n-2 and (i-j) % 7 == 0: k *= 1.2
                    if deco == "frame" and colour == "glass" and (i in (0, n-1) or j == 0): c = COL["dmetal"]
                    if deco == "frame" and colour == "yellow" and j == 2: c = COL["red"]
                    px[x, y] = tuple(min(255, int(ch*k)) for ch in c) + (255,)
    img.save(path)

def num(v): return f"{v:g}F"

def java(cls, texname, parts, uvs, W, H, fields, anim):
    lines = []; i = 0
    for name, (px_, py, pz), boxes in parts:
        isfront = name.startswith("front_")
        chain = ["CubeListBuilder.create()"]
        for b in boxes:
            u, v = uvs[i]; i += 1
            chain.append(f".texOffs({u}, {v}).addBox({', '.join(num(n) for n in b[:6])})")
        cubes = "\n\t\t\t\t".join(chain)
        pose = f"PartPose.offset({num(px_)}, {num(py)}, {num(pz)})"
        if isfront:  # a steering pivot with the rolling wheel inside it
            lines.append(f'\t\troot.addOrReplaceChild("{name}", CubeListBuilder.create(), {pose})\n'
                         f'\t\t\t\t.addOrReplaceChild("wheel", {cubes}, PartPose.ZERO);')
        else:
            lines.append(f'\t\troot.addOrReplaceChild("{name}", {cubes}, {pose});')
    src = f'''// Generated by tools/make_assets.py
package com.tractorsub.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.tractorsub.TractorSubMod;

public class {cls} extends EntityModel<VehicleRenderState> {{
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(TractorSubMod.id("{texname}"), "main");

{fields[0]}
	public {cls}(ModelPart root) {{
		super(root);
{fields[1]}	}}

	public static LayerDefinition createLayer() {{
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
{chr(10).join(lines)}
		return LayerDefinition.create(mesh, {W}, {H});
	}}

	@Override
	public void setupAnim(VehicleRenderState state) {{
		super.setupAnim(state);
{anim}	}}
}}
'''
    open(f"{CLIENT}/{cls}.java", "w").write(src)

def build(cls, texname, parts, rear_r, front_r, extra_fields=(), extra_anim=""):
    uvs, W, H = pack(parts)
    texture(parts, uvs, W, H, f"{A}/textures/entity/{texname}.png")
    names = [("rearLeft", "rear_left"), ("rearRight", "rear_right"), ("frontLeft", "front_left"), ("frontRight", "front_right")]
    decl = [f for f, _ in names] + ["frontLeftWheel", "frontRightWheel"] + [f for f, _ in extra_fields]
    fields = "".join(f"\tprivate final ModelPart {f};\n" for f in decl)
    init = "".join(f'\t\tthis.{f} = root.getChild("{p}");\n' for f, p in names + list(extra_fields))
    init += '\t\tthis.frontLeftWheel = this.frontLeft.getChild("wheel");\n\t\tthis.frontRightWheel = this.frontRight.getChild("wheel");\n'
    anim = f'''		// wheel angle = distance / radius
		float rear = state.rolled / {rear_r/16:g}F;
		float front = state.rolled / {front_r/16:g}F;
		this.rearLeft.xRot = rear;
		this.rearRight.xRot = rear;
		this.frontLeftWheel.xRot = front;
		this.frontRightWheel.xRot = front;
		this.frontLeft.yRot = state.steering;
		this.frontRight.yRot = state.steering;
''' + extra_anim
    java(cls, texname, parts, uvs, W, H, (fields, init), anim)

build("TractorModel", "tractor", TRACTOR, 7, 5)
build("SubmarineModel", "submarine", SUB, 4, 4, [("propeller", "propeller")], '''		this.propeller.zRot = state.swimming ? state.ageInTicks * 0.9F : state.rolled * 4.0F;
		// the wheels fold away under water
		this.rearLeft.visible = !state.swimming;
		this.rearRight.visible = !state.swimming;
		this.frontLeft.visible = !state.swimming;
		this.frontRight.visible = !state.swimming;
''')

# ---- item icons (16x16) ----
def icon(path, draw):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); draw(ImageDraw.Draw(im)); im.save(path)
def c(n): return COL[n] + (255,)
def i_tractor(d):
    d.rectangle([8, 6, 14, 10], fill=c("red")); d.rectangle([3, 8, 9, 10], fill=c("dred"))
    d.rectangle([11, 2, 12, 6], fill=c("dmetal")); d.rectangle([3, 3, 4, 8], fill=c("seat"))
    d.ellipse([0, 7, 8, 15], fill=c("tyre")); d.rectangle([3, 10, 5, 12], fill=c("hub"))
    d.ellipse([10, 10, 15, 15], fill=c("tyre")); d.rectangle([12, 12, 13, 13], fill=c("hub"))
def i_sub(d):
    d.ellipse([1, 6, 14, 14], fill=c("yellow"), outline=c("dyellow")); d.rectangle([6, 3, 10, 6], fill=c("yellow"))
    d.rectangle([8, 0, 8, 3], fill=c("metal")); d.rectangle([8, 0, 10, 0], fill=c("metal"))
    for x in (4, 8, 12): d.rectangle([x-1, 9, x, 10], fill=c("glass"))
    d.rectangle([0, 7, 0, 13], fill=c("metal"))
icon(f"{A}/textures/item/tractor.png", i_tractor); icon(f"{A}/textures/item/submarine.png", i_sub)
Image.open(f"{A}/textures/item/tractor.png").resize((128, 128), Image.NEAREST).save(f"{A}/icon.png")

# ---- seamless looping sounds (mono, so Minecraft can position them) ----
SR = 44100
rng = np.random.default_rng(3)
def ogg(name, x):
    x = x / np.max(np.abs(x)) * .8
    with wave.open("tmp.wav", "wb") as f:
        f.setnchannels(1); f.setsampwidth(2); f.setframerate(SR); f.writeframes((x*32767).astype("<i2").tobytes())
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", "tmp.wav", "-c:a", "libvorbis", "-q:a", "5",
                    f"{A}/sounds/{name}.ogg"], check=True)
    os.remove("tmp.wav")
def lowpass(x, hz):  # circular filter keeps the loop seamless
    f = np.fft.rfftfreq(len(x), 1/SR)
    return np.fft.irfft(np.fft.rfft(x) / np.sqrt(1+(f/hz)**4), len(x))

N = SR*2; t = np.arange(N)/SR
engine = np.zeros(N)
for k in range(28):  # 14 diesel "chugs" per second
    n = int(.09*SR); tt = np.arange(n)/SR
    thump = np.sin(2*np.pi*(70*tt - 120*tt**2))*np.exp(-tt*38) + .6*lowpass(rng.standard_normal(n), 900)*np.exp(-tt*60)*2
    thump *= np.minimum(1, tt/.003)*(1.0 if k % 2 == 0 else .65)*rng.uniform(.9, 1.1)
    engine[(np.arange(n) + k*N//28) % N] += thump
engine += .18*np.sin(2*np.pi*42*t) + .08*np.sin(2*np.pi*84*t) + .15*lowpass(rng.standard_normal(N), 300)
ogg("tractor_engine", engine)

N = SR*4; t = np.arange(N)/SR
sub = .35*np.sin(2*np.pi*55*t) + .2*np.sin(2*np.pi*82.5*t) + .1*np.sin(2*np.pi*110*t)
sub *= 1 + .25*np.sin(2*np.pi*3*t)
sub += 1.2*lowpass(rng.standard_normal(N), 180)
for _ in range(22):  # bubbles
    n = int(.07*SR); tt = np.arange(n)/SR; f0 = rng.uniform(300, 700)
    b = np.sin(2*np.pi*(f0*tt + 2500*tt**2))*np.sin(np.pi*tt/.07)**2*rng.uniform(.06, .16)
    sub[(np.arange(n) + rng.integers(N)) % N] += b
n = int(1.6*SR); tt = np.arange(n)/SR  # sonar ping once per loop
ping = .3*np.sin(2*np.pi*1180*tt)*np.exp(-tt*4)*np.minimum(1, tt/.005)*np.minimum(1, (1.6-tt)/.1)
sub[(np.arange(n) + SR//2) % N] += ping
ogg("submarine_dive", sub)

# ---- preview image of both models ----
def render(parts, yaw, size=520):
    uvs, W, H = pack(parts)
    tex = Image.open(f"{A}/textures/entity/{'tractor' if parts is TRACTOR else 'submarine'}.png").load()
    img = np.zeros((size, size, 3), np.uint8); img[:] = (215, 232, 244); zbuf = np.full((size, size), -1e9)
    a, p = math.radians(yaw), math.radians(25); S = size/50
    i = 0
    for _, (ox, oy, oz), boxes in parts:
        for b in boxes:
            x, y, z, w, h, d = b[:6]; u, v = uvs[i]; i += 1
            f = faces(u, v, w, h, d)
            quads = [("front", (x, y, z), (w, 0, 0), (0, h, 0), 1.0), ("back", (x+w, y, z+d), (-w, 0, 0), (0, h, 0), .85),
                     ("side1", (x, y, z+d), (0, 0, -d), (0, h, 0), .72), ("side2", (x+w, y, z), (0, 0, d), (0, h, 0), .72),
                     ("up", (x, y, z), (w, 0, 0), (0, 0, d), 1.1)]
            for name, o, du, dv, light in quads:
                fx, fy, fw, fh = f[name]
                nu, nv = int(max(abs(c_) for c_ in du)*S*1.7)+2, int(max(abs(c_) for c_ in dv)*S*1.7)+2
                s, tq = np.meshgrid(np.linspace(0, .999, nu), np.linspace(0, .999, nv))
                X = o[0]+ox+s*du[0]+tq*dv[0]; Y = o[1]+oy+s*du[1]+tq*dv[1]; Z = o[2]+oz+s*du[2]+tq*dv[2]
                rx = X*math.cos(a) - Z*math.sin(a); rz = X*math.sin(a) + Z*math.cos(a)
                up = -(Y-12)
                sy = up*math.cos(p) + rz*math.sin(p); depth = -rz*math.cos(p) + up*math.sin(p)
                qx = (size/2 + rx*S).astype(int); qy = (size/2 - sy*S).astype(int)
                for r, cc, dd, ss, tt_ in zip(qy.ravel(), qx.ravel(), depth.ravel(), s.ravel(), tq.ravel()):
                    if 0 <= r < size and 0 <= cc < size and dd > zbuf[r, cc]:
                        col = tex[min(W-1, int(fx+ss*fw)), min(H-1, int(fy+tt_*fh))]
                        zbuf[r, cc] = dd; img[r, cc] = [min(255, int(k*light)) for k in col[:3]]
    return Image.fromarray(img)
sheet = Image.new("RGB", (1040, 1040))
for row, parts in enumerate((TRACTOR, SUB)):
    for col, yaw in enumerate((35, 145)):
        sheet.paste(render(parts, yaw), (col*520, row*520))
sheet.save("preview.png")  # not part of the mod
