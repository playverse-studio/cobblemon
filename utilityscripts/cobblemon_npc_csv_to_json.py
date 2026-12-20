import json
import os
import time
from io import StringIO

import pandas as pd
import requests

from scriptutils import printCobblemonHeader, print_cobblemon_script_description, print_cobblemon_script_footer, \
    print_list_filtered, print_warning, sanitize_pokemon

SHEET_BASE_URL = 'https://docs.google.com/spreadsheets/d/e/2PACX-1vRrzepexgCvAMsvxhN_u_WV0VzIqcjJQb65Rtk-UhUtndRoXS-80lFlWgqLTHHThGMz3CqPrV8memOb/pub?single=true&output=csv&gid='
NPC_CLASSES_GID = '0'
PARTY_POOLS_GID = '295609571'
PARTY_COMPOSITIONS_GID = '1855392430'
MOVESET_BUILDERS_GID = '883883971'

DATA_DIR = '../common/src/main/resources/data/cobblemon'
PARTY_POOLS_DIR = f'{DATA_DIR}/party_pools'
PARTY_COMPOSITIONS_DIR = f'{DATA_DIR}/party_compositions'
MOVESET_BUILDERS_DIR = f'{DATA_DIR}/moveset_builders'
NPCS_DIR = f'{DATA_DIR}/npcs'

NAMESPACE = 'cobblemon'

# Defaults for NPC class properties that the sheet doesn't cover. These are only added when the NPC JSON
# doesn't already have the property, so hand-edited values are never overwritten.
NPC_DEFAULTS = {
    'hitbox': 'player',
    'variation': {
        'gender': ['male', 'female']
    },
    'names': [],
    'behaviours': [
        {
            'type': 'cobblemon:apply_behaviours',
            'behaviours': [
                'cobblemon:battler',
                'cobblemon:standard_battle_interaction',
                'cobblemon:looks_around',
                'cobblemon:wanders',
                'cobblemon:chats',
                'cobblemon:uses_healing_machine'
            ]
        }
    ],
    'autoHealParty': False,
    'skill': 5,
}

PARTY_DEFAULTS = {
    'type': 'composed_pool',
    'isStatic': True,
    'useFixedRandom': False,
}

# Report lists
report_unknown_moveset_builders = []
report_unknown_pools = []
report_unknown_compositions = []
report_npcs_without_pool = []
report_npcs_without_composition = []
report_orphaned_files = []
report_bad_numbers = []


def main():
    printCobblemonHeader()
    script_name = "Cobblemon NPC Generator"
    script_description = ("This script generates party pools, party compositions, moveset builders and NPC classes "
                          "from the NPC Google Spreadsheet. Pools, compositions and moveset builders are written from "
                          "the sheet, while NPC class JSONs are merged so that properties not covered by the sheet are "
                          "kept.")
    print_cobblemon_script_description(script_name, script_description)

    moveset_builders_df = load_sheet(MOVESET_BUILDERS_GID)
    compositions_df = load_sheet(PARTY_COMPOSITIONS_GID)
    pools_df = load_sheet(PARTY_POOLS_GID)
    npcs_df = load_sheet(NPC_CLASSES_GID)

    moveset_builder_ids = write_moveset_builders(moveset_builders_df)
    composition_ids = write_party_compositions(compositions_df)
    pool_ids = write_party_pools(pools_df, known_ids(MOVESET_BUILDERS_DIR) | moveset_builder_ids)
    write_npcs(npcs_df, known_ids(PARTY_POOLS_DIR) | pool_ids, known_ids(PARTY_COMPOSITIONS_DIR) | composition_ids)

    report_orphans(MOVESET_BUILDERS_DIR, moveset_builder_ids)
    report_orphans(PARTY_COMPOSITIONS_DIR, composition_ids)
    report_orphans(PARTY_POOLS_DIR, pool_ids)

    print_report("Moveset builders referenced by pool entries that don't exist (left out of the pool, since the game would fail to load it):",
                 report_unknown_moveset_builders)
    print_report("Pools referenced by NPC classes that don't exist (party left unchanged):", report_unknown_pools)
    print_report("Compositions referenced by NPC classes that don't exist (party left unchanged):", report_unknown_compositions)
    print_report("NPC classes with no pool in the sheet or JSON (party left unchanged):", report_npcs_without_pool)
    print_report("NPC classes with no composition in the sheet or JSON (party left unchanged):", report_npcs_without_composition)
    print_report("Values that are not whole numbers (ignored):", report_bad_numbers)
    print_report("Files in the data folders that are not in the sheet (not deleted):", report_orphaned_files)

    print_cobblemon_script_footer("Thanks for using the Cobblemon NPC Generator!")


# ---------------------------------------------------------------------------
# Sheet loading helpers
# ---------------------------------------------------------------------------

def load_sheet(gid, max_retries=5):
    url = SHEET_BASE_URL + gid
    delay = 1
    for attempt in range(max_retries):
        try:
            response = requests.get(url, timeout=10)
            response.raise_for_status()
            csv_text = response.content.decode('utf-8')
            df = pd.read_csv(StringIO(csv_text), dtype=str, keep_default_na=False)
            df.columns = [column.strip() for column in df.columns]
            return df.map(lambda value: value.strip() if isinstance(value, str) else value)
        except requests.RequestException as e:
            if attempt == max_retries - 1:
                raise
            print_warning(f"Failed to download sheet gid={gid} ({e}), retrying in {delay}s")
            time.sleep(delay)
            delay *= 2


def split_list(value):
    """Splits a comma separated cell into a list of trimmed, non-empty strings."""
    return [part.strip() for part in str(value).split(',') if part.strip()]


def to_int(value, context):
    value = str(value).strip()
    if value == '':
        return None
    try:
        number = float(value)
    except ValueError:
        report_bad_numbers.append(f"{context}: '{value}'")
        return None
    if not number.is_integer():
        report_bad_numbers.append(f"{context}: '{value}'")
        return None
    return int(number)


def to_bool(value):
    return str(value).strip().lower() in ('true', 'yes', '1', 'y')


def resource(id_value):
    """Adds the cobblemon namespace to an ID unless it already has one."""
    return id_value if ':' in id_value else f'{NAMESPACE}:{id_value}'


def class_name_to_file_id(name):
    return name.strip().lower().replace(' ', '_')


def known_ids(directory):
    if not os.path.isdir(directory):
        return set()
    return {file[:-5] for file in os.listdir(directory) if file.endswith('.json')}


def report_orphans(directory, sheet_ids):
    for file_id in sorted(known_ids(directory) - sheet_ids):
        report_orphaned_files.append(f"{directory}/{file_id}.json")


def print_report(title, lines):
    if lines:
        print("\n" + title)
        print_list_filtered(lines)


def read_json(path):
    if not os.path.exists(path):
        return None
    with open(path, 'r', encoding='utf-8-sig') as f:
        return json.load(f)


def write_json(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8') as f:
        json.dump(data, f, ensure_ascii=False, indent=2)


def pokemon_to_properties(pokemon):
    """Converts a sheet Pokémon name like 'Vulpix [Alolan]' into a properties string like 'vulpix alolan'."""
    if '[' in pokemon:
        species, form = pokemon.split('[', 1)
        form = form.split(']')[0].strip().lower().replace(' ', '_')
        return f"{sanitize_pokemon(species.strip())} {form}"
    return sanitize_pokemon(pokemon)


# ---------------------------------------------------------------------------
# Moveset builders
# ---------------------------------------------------------------------------

def write_moveset_builders(df):
    print_warning("Writing moveset builders...")
    ids = set()
    for _, row in df.iterrows():
        builder_id = row['Moveset ID']
        if not builder_id:
            continue
        ids.add(builder_id)
        path = f'{MOVESET_BUILDERS_DIR}/{builder_id}.json'
        data = read_json(path) or {}
        data.setdefault('type', 'cobblemon:default')
        for slot in range(1, 5):
            data[f'slot{slot}'] = split_list(row[f'Slot {slot}'])
        write_json(path, data)
    print(f"  {len(ids)} moveset builders written")
    return ids


# ---------------------------------------------------------------------------
# Party compositions
# ---------------------------------------------------------------------------

def write_party_compositions(df):
    print_warning("Writing party compositions...")
    ids = set()
    for _, row in df.iterrows():
        composition_id = row['Composition ID']
        if not composition_id:
            continue
        ids.add(composition_id)
        path = f'{PARTY_COMPOSITIONS_DIR}/{composition_id}.json'
        data = read_json(path) or {}
        data['randomOrder'] = to_bool(row['Random Order'])
        for slot in range(1, 7):
            data[f'slot{slot}'] = split_list(row[f'Slot {slot}'])
        write_json(path, data)
    print(f"  {len(ids)} party compositions written")
    return ids


# ---------------------------------------------------------------------------
# Party pools
# ---------------------------------------------------------------------------

def build_range(minimum, maximum, default_min, default_max):
    if minimum is None and maximum is None:
        return None
    return {
        'min': default_min if minimum is None else minimum,
        'max': default_max if maximum is None else maximum
    }


def build_pool_entry(row, available_moveset_builders):
    pokemon = row['Pokémon']
    context = f"{row['Pool IDs']} / {pokemon}"
    entry = {'pokemon': pokemon_to_properties(pokemon)}

    labels = split_list(row['Labels'])
    if labels:
        entry['labels'] = labels
    required = split_list(row['Required'])
    if required:
        entry['required'] = required
    incompatible = split_list(row['Incompatible'])
    if incompatible:
        entry['incompatible'] = incompatible

    max_times = to_int(row['Max Times'], f"{context} Max Times")
    if max_times is not None:
        entry['maxSelectableTimes'] = max_times

    level_variation = build_range(to_int(row['V.Min'], f"{context} V.Min"),
                                  to_int(row['V.Max'], f"{context} V.Max"), 0, 0)
    if level_variation is not None:
        entry['levelVariation'] = level_variation

    npc_levels = build_range(to_int(row['L.Min'], f"{context} L.Min"),
                             to_int(row['L.Max'], f"{context} L.Max"), 1, 100)
    if npc_levels is not None:
        entry['npcLevels'] = npc_levels

    moveset_builders = split_list(row['Movesets'])
    known_builders = []
    for builder in moveset_builders:
        if builder.split(':', 1)[-1] in available_moveset_builders:
            known_builders.append(resource(builder))
        else:
            report_unknown_moveset_builders.append(f"{context}: {builder}")
    if known_builders:
        entry['movesetBuilders'] = known_builders

    weight = to_int(row['Weight'], f"{context} Weight")
    if weight is not None:
        entry['weight'] = weight

    return entry


def write_party_pools(df, available_moveset_builders):
    print_warning("Writing party pools...")
    pools = {}
    for _, row in df.iterrows():
        # Lowercased so the file names are valid resource locations
        pool_ids = [pool_id.lower() for pool_id in split_list(row['Pool IDs'])]
        if not pool_ids or not row['Pokémon']:
            continue
        entry = build_pool_entry(row, available_moveset_builders)
        for pool_id in pool_ids:
            pools.setdefault(pool_id, []).append(entry)

    for pool_id, entries in pools.items():
        path = f'{PARTY_POOLS_DIR}/{pool_id}.json'
        data = read_json(path) or {}
        data['entries'] = entries
        write_json(path, data)
    print(f"  {len(pools)} party pools written")
    return set(pools.keys())


# ---------------------------------------------------------------------------
# NPC classes
# ---------------------------------------------------------------------------

def build_party(row, existing_party, available_pools, available_compositions):
    name = row['Trainer Class Name']
    # Lowercased to match the pool file names written by write_party_pools
    pool = row['Pool'].lower()
    composition = row['Composition']
    is_composed_pool = isinstance(existing_party, dict) and \
        existing_party.get('type', '').split(':')[-1] == 'composed_pool'

    # A blank cell means "keep what the JSON already has" when the JSON already has a composed pool party
    if is_composed_pool:
        pool = pool or existing_party.get('pool', '')
        composition = composition or existing_party.get('composition', '')

    if not pool:
        report_npcs_without_pool.append(name)
        return None
    if not composition:
        report_npcs_without_composition.append(name)
        return None
    if pool.split(':', 1)[-1] not in available_pools:
        report_unknown_pools.append(f"{name}: {pool}")
        return None
    if composition.split(':', 1)[-1] not in available_compositions:
        report_unknown_compositions.append(f"{name}: {composition}")
        return None

    # Keep any extra settings from an existing composed pool party, but start fresh if it was another party type
    if is_composed_pool:
        party = dict(existing_party)
    else:
        party = {}
    for key, value in PARTY_DEFAULTS.items():
        party.setdefault(key, value)

    min_party = to_int(row['Min Party'], f"{name} Min Party")
    max_party = to_int(row['Max Party'], f"{name} Max Party")
    if min_party is not None:
        party['minPokemon'] = min_party
    else:
        party.setdefault('minPokemon', 1)
    if max_party is not None:
        party['maxPokemon'] = max_party
    else:
        party.setdefault('maxPokemon', 6)
    party['pool'] = resource(pool)
    party['composition'] = resource(composition)
    return party


def write_npcs(df, available_pools, available_compositions):
    print_warning("Writing NPC classes...")
    count = 0
    for _, row in df.iterrows():
        name = row['Trainer Class Name']
        if not name:
            continue
        path = f'{NPCS_DIR}/{class_name_to_file_id(name)}.json'
        data = read_json(path) or {}

        for key, value in NPC_DEFAULTS.items():
            if key not in data:
                data[key] = json.loads(json.dumps(value))

        if row['Hitbox']:
            data['hitbox'] = row['Hitbox'].lower()

        if name not in data['names']:
            data['names'].insert(0, name)

        party = build_party(row, data.get('party'), available_pools, available_compositions)
        if party is not None:
            data['party'] = party

        write_json(path, data)
        count += 1
    print(f"  {count} NPC classes written")


if __name__ == "__main__":
    main()
