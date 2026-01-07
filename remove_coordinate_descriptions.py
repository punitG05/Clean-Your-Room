#!/usr/bin/env python3
"""
Script to remove redundant description fields from coordinates sections
in location JSON files.
"""

import json
from pathlib import Path

def remove_descriptions_from_coordinates(data):
    """Remove description fields from coordinates sections"""
    if 'coordinates' not in data:
        return
    
    coords = data['coordinates']
    
    # Remove descriptions from furniture
    if 'furniture' in coords:
        for key, furniture_data in coords['furniture'].items():
            if isinstance(furniture_data, dict) and 'description' in furniture_data:
                del furniture_data['description']
    
    # Remove descriptions from scatteredItems
    if 'scatteredItems' in coords:
        for key, item_data in coords['scatteredItems'].items():
            if isinstance(item_data, dict) and 'description' in item_data:
                del item_data['description']
    
    # Remove description from scatteredItems root if it exists
    if 'scatteredItems' in coords and isinstance(coords['scatteredItems'], dict):
        if 'description' in coords['scatteredItems']:
            del coords['scatteredItems']['description']

def process_location_file(file_path):
    """Process a single location JSON file"""
    print(f"Processing {file_path.name}...")
    
    with open(file_path, 'r', encoding='utf-8') as f:
        data = json.load(f)
    
    # Count descriptions before removal
    desc_count = 0
    if 'coordinates' in data:
        coords = data['coordinates']
        if 'furniture' in coords:
            for furniture_data in coords['furniture'].values():
                if isinstance(furniture_data, dict) and 'description' in furniture_data:
                    desc_count += 1
        if 'scatteredItems' in coords:
            for item_data in coords['scatteredItems'].values():
                if isinstance(item_data, dict) and 'description' in item_data:
                    desc_count += 1
    
    # Remove descriptions
    remove_descriptions_from_coordinates(data)
    
    # Write back to file
    with open(file_path, 'w', encoding='utf-8') as f:
        json.dump(data, f, indent=2, ensure_ascii=False)
    
    print(f"  ✓ Removed {desc_count} description field(s) from {file_path.name}")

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
    
    for file_path in location_files:
        if file_path.exists():
            process_location_file(file_path)
        else:
            print(f"Warning: {file_path} not found")
    
    print("\n✓ All files processed!")

if __name__ == '__main__':
    main()

