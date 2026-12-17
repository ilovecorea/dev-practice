# 기본값에 리스트를 쓰면 생기는 문제
def add_error(code, errors=[]):
    errors.append(code)
    return errors


print(add_error("E01"))
print(add_error("E02"))


def add_error_ok(code, errors=None):
    if errors is None:
        errors = []
    errors.append(code)
    return errors


print(add_error_ok("E01"))
print(add_error_ok("E02"))
