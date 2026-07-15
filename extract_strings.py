import os
import re
from xml.etree import ElementTree as ET

layout_dir = "app/src/main/res/layout"
strings_xml_path = "app/src/main/res/values/strings.xml"

# Parse existing strings.xml
tree = ET.parse(strings_xml_path)
root = tree.getroot()

existing_strings = set()
for child in root:
    existing_strings.add(child.attrib['name'])

new_strings = {}
string_counter = 1

def generate_string_name(text):
    # Create a basic slug from the text
    slug = re.sub(r'[^a-zA-Z0-9]', '_', text.lower())
    slug = re.sub(r'_+', '_', slug).strip('_')
    if not slug:
        slug = "string"
    if len(slug) > 20:
        slug = slug[:20]
    return f"extracted_{slug}"

for filename in os.listdir(layout_dir):
    if filename.endswith(".xml"):
        filepath = os.path.join(layout_dir, filename)
        with open(filepath, 'r') as f:
            content = f.read()

        # Find android:text="..."
        # Need to handle different quote styles and avoid replacing existing @string/
        matches = re.finditer(r'android:text="([^"@][^"]*)"', content)
        
        for match in matches:
            text = match.group(1)
            name = generate_string_name(text)
            
            # Ensure unique name
            original_name = name
            suffix = 1
            while name in existing_strings or name in new_strings.values():
                name = f"{original_name}_{suffix}"
                suffix += 1
                
            new_strings[text] = name
            
            # Replace in content
            content = content.replace(match.group(0), f'android:text="@string/{name}"')
            
        with open(filepath, 'w') as f:
            f.write(content)

# Update strings.xml
for text, name in new_strings.items():
    string_elem = ET.SubElement(root, 'string')
    string_elem.set('name', name)
    string_elem.text = text

# Write updated strings.xml (using basic formatting)
# To preserve formatting, we can just append to the file if it's simpler, 
# but ET.write works. Let's just append to be safe with formatting.
