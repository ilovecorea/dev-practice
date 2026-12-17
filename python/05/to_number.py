import sys
from decimal import Decimal

value = sys.argv[1]
print(int(value) if sys.argv[2] == "int" else Decimal(value))
