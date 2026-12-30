#!/usr/bin/env python3
"""Generates item models and crafting recipes for the v1.2.0 core chain.

Run from the addon directory:  python3 tools/gen_v12_data.py
"""
import json
import os

ROOT = os.path.join(os.path.dirname(__file__), '..', 'src', 'main', 'resources')
MODELS = os.path.join(ROOT, 'assets', 'draconicntm', 'models', 'item')
RECIPES = os.path.join(ROOT, 'data', 'draconicntm', 'recipe')
TEXTURES_MODULE = os.path.join(ROOT, 'assets', 'draconicntm', 'textures', 'module')

NS = 'draconicntm'

# --------------------------------------------------------------------------- data tables

# Base Dragon Core: 4 gold corners + 4 unawakened draconium ingots on the edges + diamond center.
BASE_CORE = 'item_dragon_core'
CORES = [
    'item_dragon_core',
    'item_dense_dragon_core',
    'item_compressed_dragon_core',
    'item_enriched_dragon_core',
    'item_crystalline_dragon_core',
    'item_draconic_singularity',
    'item_draconic_nexus',
    'item_ascendant_dragon_core',
]
RAD_CORE = 'item_rad_core'
DIGAMMA_CORE = 'item_digamma_core'
CORE_ITEMS = CORES + [RAD_CORE, DIGAMMA_CORE]

MODULES = [
    'item_draconic_rad_shield',
    'item_chaotic_rad_shield',
    'item_chaotic_digamma_shield',
]

REMOVED = [
    'item_wyvern_rad_shield',
    'item_wyvern_digamma_shield',
    'item_draconic_digamma_shield',
    'item_chaotic_large_digamma_shield',
]

REMOVED_TEXTURES = [
    'wyvern_rad_shield',
    'wyvern_digamma_shield',
    'draconic_digamma_shield',
    'chaotic_large_digamma_shield',
]


def item(id_):
    return {'item': id_ if ':' in id_ else f'{NS}:{id_}'}


def recipe(name, pattern, key, result):
    data = {
        'type': 'minecraft:crafting_shaped',
        'category': 'misc',
        'key': key,
        'pattern': pattern,
        'result': {'count': 1, 'id': f'{NS}:{result}'},
    }
    write_json(os.path.join(RECIPES, name + '.json'), data)


def write_json(path, data):
    with open(path, 'w', encoding='utf-8', newline='\n') as f:
        json.dump(data, f, indent=2, ensure_ascii=False)
        f.write('\n')


def main():
    os.makedirs(MODELS, exist_ok=True)
    os.makedirs(RECIPES, exist_ok=True)

    # --- clean up files of items that no longer exist in v1.2.0
    for name in REMOVED:
        for path in (os.path.join(MODELS, name + '.json'), os.path.join(RECIPES, name + '.json')):
            if os.path.exists(path):
                os.remove(path)
                print('removed', os.path.normpath(path))
    for name in REMOVED_TEXTURES:
        path = os.path.join(TEXTURES_MODULE, name + '.png')
        if os.path.exists(path):
            os.remove(path)
            print('removed', os.path.normpath(path))

    # --- item models for the cores (simple generated sprites)
    for name in CORE_ITEMS:
        write_json(os.path.join(MODELS, name + '.json'), {
            'parent': 'minecraft:item/generated',
            'textures': {'layer0': f'{NS}:item/{name}'},
        })

    # --- base core (screenshot recipe)
    recipe('item_dragon_core', ['GDG', 'DXD', 'GDG'], {
        'G': item('minecraft:gold_ingot'),
        'D': {'tag': 'c:ingots/draconium'},
        'X': item('minecraft:diamond'),
    }, BASE_CORE)

    # --- 5 -> 1 compression chain (plus shape)
    for i in range(1, len(CORES)):
        recipe(CORES[i], [' C ', 'CCC', ' C '], {'C': item(CORES[i - 1])}, CORES[i])

    # --- 4 x T6 + 4 x T5 = 75,000 base cores = 300k draconium + 300k gold + 75k diamonds
    recipe(RAD_CORE, ['ABA', 'B B', 'ABA'], {
        'A': item(CORES[6]),
        'B': item(CORES[5]),
    }, RAD_CORE)

    # --- 3 x T7 + 1 x T6 = 250,000 base cores = 1M draconium + 1M gold + 250k diamonds
    recipe(DIGAMMA_CORE, ['AAA', ' B ', '   '], {
        'A': item(CORES[7]),
        'B': item(CORES[6]),
    }, DIGAMMA_CORE)

    # --- module recipes
    recipe('item_draconic_rad_shield', ['GAG', 'AEA', 'GAG'], {
        'G': item('minecraft:gold_ingot'),
        'A': {'tag': 'c:ingots/draconium_awakened'},
        'E': item('draconicevolution:awakened_core'),
    }, 'item_draconic_rad_shield')

    recipe('item_chaotic_rad_shield', ['CNC', 'NRN', 'CNC'], {
        'C': item('draconicevolution:chaotic_core'),
        'N': item('minecraft:nether_star'),
        'R': item(RAD_CORE),
    }, 'item_chaotic_rad_shield')

    recipe('item_chaotic_digamma_shield', ['CNC', 'NDN', 'CNC'], {
        'C': item('draconicevolution:chaotic_core'),
        'N': item('minecraft:nether_star'),
        'D': item(DIGAMMA_CORE),
    }, 'item_chaotic_digamma_shield')

    print('done')


if __name__ == '__main__':
    main()
