from tools.texturegen.pixel_workbench import load,save,Path
root=Path('resources/assets/nightmare/textures/blocks')
out=Path('scratch/bluebrew')
def src(name):
    p=root/('ifhy'+name+'.png')
    im=load(p)
    if name!='CisternInterface':
        backup=out/'original'/p.name
        backup.parent.mkdir(exist_ok=True)
        if not backup.exists(): backup.write_bytes(p.read_bytes())
        im=load(backup)
    return im
def write(im,name):
    assert im.size==(16,16) and im.getextrema()[3]==(255,255)
    save(im,out/'draft'/('ifhy'+name+'.png'))
for suffix in ['','_input','_output']:
    name='ReinforcedGearBox'+suffix
    im=src(name)
    for x in range(16):
        for y in range(16):
            r,g,b,a=im.getpixel((x,y))
            if b>r:
                assert min(x,y,15-x,15-y)<2
                im.putpixel((x,y),{80:(18,44,98),121:(48,107,201),165:(87,156,250)}[r])
    write(im,name)
default=Path('BTWSRC/assets/minecraft/textures')
im=src('CisternInterface')
stone=load(default/'blocks/stone.png')
for x in range(16):
    for y in range(16):
        r,g,b,a=im.getpixel((x,y))
        if r!=g or g!=b:
            v=stone.getpixel((x,y))[0]+19
            im.putpixel((x,y),(v,v,v))
stand=load(default/'items/brewing_stand.png')
for x in range(16):
    for y in range(16):
        r,g,b,a=stand.getpixel((x,y))
        if a and r==g==b:
            v=int(r*.69)
            stand.putpixel((x,y),(v,v,v+5))
im.alpha_composite(stand)
src('BrewingInterface')
write(im,'BrewingInterface')
pipe=src('BrewingInterface_pipe')
for x in range(16):
    for y in range(16):
        r,g,b,a=pipe.getpixel((x,y))
        v=round(24+.48*r+.15*g+.24*(stone.getpixel((x,y))[0]-125))
        pipe.putpixel((x,y),(v-3,v-2,v+2))
write(pipe,'BrewingInterface_pipe')
from PIL import Image,ImageDraw,ImageFont
sheet=Image.new('RGB',(900,210),'#232831')
draw=ImageDraw.Draw(sheet)
for i,(name,label) in enumerate(zip(['ReinforcedGearBox','ReinforcedGearBox_input','ReinforcedGearBox_output','BrewingInterface','BrewingInterface_pipe'],['Gearbox','Input','Output','Brewing interface','Pipe'])):
    tile=load(out/'draft'/('ifhy'+name+'.png'))
    sheet.paste(tile.resize((160,160),Image.Resampling.NEAREST),(10+i*180,10))
    draw.text((90+i*180,189),label,font=ImageFont.truetype('segoeui.ttf',16),anchor='mm',fill='white')
save(sheet,out/'preview.png')
