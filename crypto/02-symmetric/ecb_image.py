# 단색 도형 그림의 픽셀 바이트를 AES-256 ECB와 CBC로 암호화해 PNG 세 장(원본, ECB, CBC)으로 저장한다.
# 사용: python3 ecb_image.py <출력 폴더>   (openssl 이 PATH 에 있어야 한다)
import os, struct, subprocess, sys, zlib

W, H = 192, 96                      # 픽셀 바이트 수(192*96*3)가 16의 배수라 -nopad 로 암호화할 수 있다
out = sys.argv[1]

def shape(x, y):
    # 흰 바탕에 파란 사각형 둘과 주황 원 하나를 그린다
    if 16 <= x < 72 and 16 <= y < 80: return (37, 99, 235)
    if (x - 128) ** 2 + (y - 48) ** 2 < 30 ** 2: return (217, 119, 6)
    if 176 <= x < 186 and 10 <= y < 86: return (37, 99, 235)
    return (255, 255, 255)

raw = bytes(c for y in range(H) for x in range(W) for c in shape(x, y))

def png(path, data):
    rows = b''.join(b'\x00' + data[y * W * 3:(y + 1) * W * 3] for y in range(H))
    def chunk(t, d): return struct.pack('>I', len(d)) + t + d + struct.pack('>I', zlib.crc32(t + d))
    with open(path, 'wb') as f:
        f.write(b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', W, H, 8, 2, 0, 0, 0))
                + chunk(b'IDAT', zlib.compress(rows)) + chunk(b'IEND', b''))

def enc(mode):
    key = os.urandom(32).hex()
    args = ['openssl', 'enc', f'-aes-256-{mode}', '-nopad', '-K', key]
    if mode == 'cbc': args += ['-iv', os.urandom(16).hex()]
    return subprocess.run(args, input=raw, capture_output=True, check=True).stdout

png(f'{out}/plain.png', raw)
png(f'{out}/ecb.png', enc('ecb'))
png(f'{out}/cbc.png', enc('cbc'))
