"""Tiny SNBT writer + FTB Quests helpers."""
import hashlib, json


class L(int):  # long
    pass


class D(float):  # double
    pass


def _key(k):
    import re
    return k if re.fullmatch(r"[A-Za-z0-9_.+-]+", k) else json.dumps(k)


def dumps(v, ind=0):
    t = "\t"
    if isinstance(v, bool):
        return "true" if v else "false"
    if isinstance(v, L):
        return f"{int(v)}L"
    if isinstance(v, D):
        return f"{float(v)}d"
    if isinstance(v, int):
        return str(v)
    if isinstance(v, float):
        return f"{v}d"
    if isinstance(v, str):
        return json.dumps(v, ensure_ascii=False)
    if isinstance(v, list):
        if not v:
            return "[ ]"
        inner = "\n".join(t * (ind + 1) + dumps(x, ind + 1) for x in v)
        return "[\n" + inner + "\n" + t * ind + "]"
    if isinstance(v, dict):
        if not v:
            return "{ }"
        inner = "\n".join(t * (ind + 1) + f"{_key(k)}: " + dumps(x, ind + 1) for k, x in sorted(v.items()))
        return "{\n" + inner + "\n" + t * ind + "}"
    raise TypeError(type(v))


def hid(*parts):
    h = hashlib.sha1("/".join(parts).encode()).hexdigest()[:16].upper()
    # FTB ids must not start with 0 after parsing? keep first nibble non-zero for safety
    # keep ids positive and non-zero-led so every FTB parser reads them the same way
    h = "1234567"[int(h[0], 16) % 7] + h[1:]
    return h
