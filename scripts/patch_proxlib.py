"""Port the pinned ProxLib 0.2.4 reader for Minecraft versions without Tuple."""
from io import BytesIO
import json
from struct import pack, unpack
from zipfile import ZipFile


OLD_PAIR = b"net/minecraft/util/Tuple"
# Minecraft 26.3 ships Commons Lang, whose MutablePair supports a null right value.
NEW_PAIR = b"org/apache/commons/lang3/tuple/MutablePair"
READER = "me/enderkill98/proxlib/ProxPlayerReader.class"
METHOD_NAMES = {b"getA": b"getLeft", b"getB": b"getRight", b"setB": b"setRight"}
CONSTANT_SIZES = {
    3: 4, 4: 4, 5: 8, 6: 8, 7: 2, 8: 2, 9: 4, 10: 4, 11: 4,
    12: 4, 15: 3, 16: 2, 17: 4, 18: 4, 19: 2, 20: 2,
}


def patch_reader(bytecode):
    source = BytesIO(bytecode)
    result = BytesIO()
    result.write(source.read(8))  # Magic and class-file version.
    pool_count = source.read(2)
    result.write(pool_count)
    remaining = unpack(">H", pool_count)[0] - 1
    replaced = set()
    while remaining:
        tag = source.read(1)[0]
        result.write(bytes([tag]))
        if tag == 1:  # CONSTANT_Utf8, including class names, descriptors and signatures.
            length = unpack(">H", source.read(2))[0]
            value = source.read(length)
            if OLD_PAIR in value or value in METHOD_NAMES:
                replaced.add(value)
                value = METHOD_NAMES.get(value, value.replace(OLD_PAIR, NEW_PAIR))
            result.write(pack(">H", len(value)))
            result.write(value)
        else:
            result.write(source.read(CONSTANT_SIZES[tag]))
        remaining -= 2 if tag in (5, 6) else 1

    if not {OLD_PAIR, *METHOD_NAMES}.issubset(replaced):
        raise ValueError("Unexpected ProxLib reader bytecode")
    result.write(source.read())
    return result.getvalue()


def patch_proxlib(upstream, version, minecraft_versions):
    result = BytesIO()
    with ZipFile(BytesIO(upstream)) as source, ZipFile(result, "w") as archive:
        reader = patch_reader(source.read(READER))
        metadata = json.loads(source.read("fabric.mod.json"))
        if metadata["id"] != "proxlib" or metadata["version"] != "0.2.4":
            raise ValueError("Expected ProxLib 0.2.4")
        metadata["version"] = f"0.2.4+patpat.{version}"
        metadata["depends"]["minecraft"] = minecraft_versions
        for entry in source.infolist():
            if entry.filename == READER:
                data = reader
            elif entry.filename == "fabric.mod.json":
                data = json.dumps(metadata, indent=2).encode() + b"\n"
            else:
                data = source.read(entry)
            archive.writestr(entry, data)
    return result.getvalue()
