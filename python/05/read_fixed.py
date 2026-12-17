from layout import LAYOUT, cut, signed_int

with open("partner_20261216.dat", "rb") as f:
    for raw in f:
        raw = raw.rstrip(b"\n")
        kind = raw[:1].decode("ascii")
        rec = cut(raw, LAYOUT[kind])
        if kind == "D":
            rec["amount"] = signed_int(rec.pop("sign"), rec["amount"])
        print(rec)
