import locale
import sys

print("표준 출력:", sys.stdout.encoding)
print("open 기본값:", locale.getpreferredencoding(False))
print("UTF-8 모드:", sys.flags.utf8_mode)
