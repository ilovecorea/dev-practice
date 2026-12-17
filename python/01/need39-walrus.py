import sys

if sys.version_info < (3, 9):
    sys.exit("Python 3.9 이상이 필요합니다. 현재 버전: " + sys.version.split()[0])

if (n := len(sys.argv)) > 1:
    print("인자", n - 1, "개")
