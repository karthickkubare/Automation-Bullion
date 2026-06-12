import os

cp_raw = open(r"d:\work practise\trade\run.cp", "r").read().strip()
# Deduplicate by jar name (keeping the latest version)
jar_map = {} # jar_name -> (version, full_path)

def get_jar_info(path):
    # e.g. C:\Users\Logimax\.m2\repository\org\apache\poi\poi\5.2.5\poi-5.2.5.jar
    parts = path.split(os.sep)
    if not parts[-1].endswith(".jar"):
        return None, None, path
    jar_name_with_version = parts[-1] # e.g. poi-5.2.5.jar
    # Try to extract base name and version
    # Most jars follow pattern name-version.jar
    name_parts = jar_name_with_version[:-4].split('-')
    version = ""
    name = ""
    # Usually the last part(s) are numeric version
    for ip, p in enumerate(name_parts):
        if p and p[0].isdigit():
            name = "-".join(name_parts[:ip])
            version = "-".join(name_parts[ip:])
            break
    if not name:
        name = jar_name_with_version[:-4]
    return name, version, path

for p in cp_raw.split(';'):
    if not p.strip(): continue
    name, version, path = get_jar_info(p.strip())
    if not name:
        # Not a jar (e.g. target/classes)
        jar_map[p] = ("", p)
        continue
    if name not in jar_map or version > jar_map[name][0]:
        jar_map[name] = (version, path)

# Add missing direct dependencies or fixes for the specific error
# UnsynchronizedByteArrayOutputStream$Builder is in commons-io 2.12.0+
# I'll force commons-io 2.20.0
jar_map["commons-io"] = ("2.20.0", r"C:\Users\Logimax\.m2\repository\commons-io\commons-io\2.20.0\commons-io-2.20.0.jar")

final_cp = ";".join([v[1] for v in jar_map.values()])
# Also add target/classes and src/main/resources
if r"target\classes" not in final_cp: final_cp += r";target\classes"
if r"src\main\resources" not in final_cp: final_cp += r";src\main\resources"

with open(r"d:\work practise\trade\run_deduped.cp", "w") as f:
    f.write(final_cp)
print("Deduplicated CP written to run_deduped.cp")
