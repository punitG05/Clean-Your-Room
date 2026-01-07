#!/usr/bin/env python3
"""
Script to rename all objects in location JSON files with location prefixes
and number duplicates in the format: location_objectname_number
"""

import json
import os
from collections import defaultdict
from pathlib import Path

def normalize_name_for_comparison(name):
    """Normalize object name for comparison (remove location prefix if present)"""
    # Remove location prefixes if they exist
    for prefix in ['bedroom_', 'kitchen_', 'bathroom_', 'living_room_']:
        if name.startswith(prefix):
            name = name[len(prefix):]
    return name.lower().strip()

def sanitize_name(name):
    """Convert name to underscore-based format: replace spaces and remove brackets"""
    # Remove brackets and their contents, or just remove brackets
    name = name.replace('(', '_').replace(')', '_')
    # Replace spaces with underscores
    name = name.replace(' ', '_')
    # Remove multiple consecutive underscores
    while '__' in name:
        name = name.replace('__', '_')
    # Remove leading/trailing underscores
    name = name.strip('_')
    return name

def collect_all_object_names(data):
    """Collect all object names from objects array and contained objects"""
    names = []
    
    def collect_from_list(obj_list):
        for obj in obj_list:
            names.append(obj['name'])
            if 'containedObjects' in obj and obj['containedObjects']:
                collect_from_list(obj['containedObjects'])
    
    collect_from_list(data['objects'])
    return names

def rename_object_in_location(location_name, object_name, name_to_count, name_to_index):
    """Generate new name for object with location prefix and number if duplicate"""
    # Check if name already has location prefix
    prefix = f"{location_name}_"
    if object_name.startswith(prefix):
        # Already has prefix, remove it to get base name
        base_name = object_name[len(prefix):]
    else:
        base_name = object_name
    
    # Sanitize the base name
    sanitized_base = sanitize_name(base_name)
    normalized = normalize_name_for_comparison(object_name)
    count = name_to_count[normalized]
    
    if count == 1:
        # No duplicates, just add location prefix
        return f"{location_name}_{sanitized_base}"
    else:
        # Has duplicates, add number (1-indexed)
        index = name_to_index[normalized]
        name_to_index[normalized] += 1
        return f"{location_name}_{sanitized_base}_{index}"

def process_location_file(file_path):
    """Process a single location JSON file"""
    print(f"\nProcessing {file_path.name}...")
    
    with open(file_path, 'r', encoding='utf-8') as f:
        data = json.load(f)
    
    location_name = data['name']
    
    # Step 1: Collect all object names (including contained objects)
    all_names = collect_all_object_names(data)
    
    # Step 2: Count normalized names to identify duplicates
    name_to_count = defaultdict(int)
    for name in all_names:
        normalized = normalize_name_for_comparison(name)
        name_to_count[normalized] += 1
    
    # Step 3: Create mapping of old names to new names
    name_mapping = {}
    name_to_index = defaultdict(lambda: 1)  # Start numbering from 1
    
    def process_object_list(obj_list, is_contained=False):
        """Process objects and contained objects recursively"""
        for obj in obj_list:
            old_name = obj['name']
            new_name = rename_object_in_location(location_name, old_name, name_to_count, name_to_index)
            name_mapping[old_name] = new_name
            obj['name'] = new_name
            if not is_contained:  # Only print top-level objects to avoid clutter
                print(f"  {old_name} -> {new_name}")
            
            # Process contained objects
            if 'containedObjects' in obj and obj['containedObjects']:
                process_object_list(obj['containedObjects'], is_contained=True)
    
    process_object_list(data['objects'])
    
    # (Contained objects are already processed in Step 3 above)
    
    # Step 4: Update coordinates sections
    if 'coordinates' in data:
        # Update furniture
        if 'furniture' in data['coordinates']:
            new_furniture = {}
            for key, furniture_data in data['coordinates']['furniture'].items():
                old_name = furniture_data.get('name', '')
                if old_name in name_mapping:
                    furniture_data['name'] = name_mapping[old_name]
                    # Update key to match new name (normalize for key)
                    new_key = key
                    if old_name != name_mapping[old_name]:
                        # Create new key based on new name
                        new_key = sanitize_name(name_mapping[old_name]).lower()
                    new_furniture[new_key] = furniture_data
                else:
                    new_furniture[key] = furniture_data
            data['coordinates']['furniture'] = new_furniture
        
        # Update scatteredItems
        if 'scatteredItems' in data['coordinates']:
            new_scattered = {}
            for key, item_data in data['coordinates']['scatteredItems'].items():
                if isinstance(item_data, dict) and 'name' in item_data:
                    old_name = item_data.get('name', '')
                    if old_name in name_mapping:
                        item_data['name'] = name_mapping[old_name]
                        # Update key to match new name
                        new_key = key
                        if old_name != name_mapping[old_name]:
                            new_key = sanitize_name(name_mapping[old_name]).lower()
                        new_scattered[new_key] = item_data
                    else:
                        new_scattered[key] = item_data
                else:
                    new_scattered[key] = item_data
            data['coordinates']['scatteredItems'] = new_scattered
    
    # Step 5: Write back to file
    with open(file_path, 'w', encoding='utf-8') as f:
        json.dump(data, f, indent=2, ensure_ascii=False)
    
    print(f"  ✓ Updated {file_path.name}")
    return name_mapping

def main():
    """Main function"""
    script_dir = Path(__file__).parent
    locations_dir = script_dir / 'data' / 'locations'
    
    location_files = [
        locations_dir / 'bedroom.json',
        locations_dir / 'kitchen.json',
        locations_dir / 'bathroom.json',
        locations_dir / 'Living_Room.json'
    ]
    
    all_mappings = {}
    
    for file_path in location_files:
        if file_path.exists():
            mapping = process_location_file(file_path)
            all_mappings[file_path.stem] = mapping
        else:
            print(f"Warning: {file_path} not found")
    
    # Step 6: Update rules.json if it exists
    rules_file = script_dir / 'data' / 'rules.json'
    if rules_file.exists():
        print(f"\nUpdating {rules_file.name}...")
        with open(rules_file, 'r', encoding='utf-8') as f:
            rules = json.load(f)
        
        updated = False
        
        # Update useRules
        if 'useRules' in rules:
            for rule in rules['useRules']:
                # Check all location mappings
                for location_mapping in all_mappings.values():
                    if rule.get('primary') in location_mapping:
                        old_primary = rule['primary']
                        rule['primary'] = location_mapping[old_primary]
                        print(f"  useRules: {old_primary} -> {rule['primary']}")
                        updated = True
                    if rule.get('secondary') in location_mapping:
                        old_secondary = rule['secondary']
                        rule['secondary'] = location_mapping[old_secondary]
                        print(f"  useRules: {old_secondary} -> {rule['secondary']}")
                        updated = True
        
        # Update giveRules
        if 'giveRules' in rules:
            for rule in rules['giveRules']:
                for location_mapping in all_mappings.values():
                    if rule.get('givenItem') in location_mapping:
                        old_item = rule['givenItem']
                        rule['givenItem'] = location_mapping[old_item]
                        print(f"  giveRules: {old_item} -> {rule['givenItem']}")
                        updated = True
                    if 'rewardObjects' in rule:
                        for i, reward in enumerate(rule['rewardObjects']):
                            for location_mapping in all_mappings.values():
                                if reward in location_mapping:
                                    old_reward = reward
                                    rule['rewardObjects'][i] = location_mapping[old_reward]
                                    print(f"  giveRules reward: {old_reward} -> {rule['rewardObjects'][i]}")
                                    updated = True
        
        if updated:
            with open(rules_file, 'w', encoding='utf-8') as f:
                json.dump(rules, f, indent=2, ensure_ascii=False)
            print(f"  ✓ Updated {rules_file.name}")
        else:
            print(f"  No updates needed for {rules_file.name}")
    
    print("\n✓ All files processed!")

if __name__ == '__main__':
    main()

