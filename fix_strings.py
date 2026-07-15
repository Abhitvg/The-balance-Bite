import re
from xml.etree import ElementTree as ET

strings_xml_path = "app/src/main/res/values/strings.xml"

# The strings we extracted previously
extracted_strings = [
    "Start your life with Balance Bite!",
    "Your Goals &amp; Diet",
    "Fitness Goal",
    "Dietary Preference",
    "Welcome to\nThe Balance Bite!",
    "Let's set up your profile to build your perfect meal plan.",
    "2000",
    "Do you have any allergens?",
    "Peanuts",
    "Dairy",
    "Gluten",
    "Complete Setup",
    "Profile",
    "Log Out",
    "Subscription Details",
    "Loading...",
    "Your Body Metrics",
    "Activity Level",
    "Delivery Address",
    "Order Summary",
    "Loading order details...",
    "$0.00",
    "Proceed to Payment",
    "Browse Meals",
    "All",
    "&lt; 500 kcal",
    "Vegan",
    "High Protein",
    "Hello!",
    "Action Required",
    "Your subscription has been paused due to an allergen conflict.",
    "Daily Calorie Target",
    "--- kcal",
    "No active subscription",
    "This Week's Meals",
    "Build My Meal Plan",
    "Welcome to\nThe Balance Bite",
    "Let's get to know you better to craft your perfect meal plan.",
    "Biological Sex (for calorie calculation)",
    "Safety First",
    "Please select any allergies or intolerances. We will strictly exclude meals containing these ingredients.",
    "BREAKFAST",
    "Oatmeal with Berries",
    "350 kcal • 15g P • 50g C • 10g F",
    "Progress &amp; Insights",
    "7 Day Streak!",
    "You've met your calorie targets",
    "30-Day Calorie History"
]

def generate_string_name(text):
    # Unescape HTML entities for the name generation
    text = text.replace('&amp;', '&').replace('&lt;', '<')
    slug = re.sub(r'[^a-zA-Z0-9]', '_', text.lower())
    slug = re.sub(r'_+', '_', slug).strip('_')
    if not slug:
        slug = "string"
    if len(slug) > 20:
        slug = slug[:20]
    return f"extracted_{slug}"

tree = ET.parse(strings_xml_path)
root = tree.getroot()

existing = set()
for child in root:
    existing.add(child.attrib['name'])

new_strings = {}
for text in extracted_strings:
    name = generate_string_name(text)
    original_name = name
    suffix = 1
    while name in existing or name in new_strings.values():
        if name in new_strings.values() and list(new_strings.keys())[list(new_strings.values()).index(name)] == text:
            break
        name = f"{original_name}_{suffix}"
        suffix += 1
    new_strings[text] = name

# We need to properly escape text for XML
def escape_xml(text):
    return text.replace('&', '&amp;').replace('<', '&lt;').replace('>', '&gt;').replace('"', '&quot;').replace("'", '&apos;')

# We will just write a new strings.xml
with open(strings_xml_path, 'w') as f:
    f.write('<?xml version="1.0" encoding="utf-8"?>\n')
    f.write('<resources>\n')
    f.write('    <string name="app_name">The Balance Bite</string>\n')
    
    for text, name in new_strings.items():
        # The text might already have &amp; or &lt; because it came from regex match on XML
        # But we also have \n which needs to be preserved as actual newline or \n depending on how it was.
        # Let's just output it carefully. If the text already has &amp; we shouldn't double-escape it.
        # But wait, python script matching "([^"@][^"]*)" means \n might be literal \n in the file.
        # Actually it's safer to just write the raw matched text.
        # Wait, the extracted_strings array above contains literal \n characters (escaped in python string) 
        # and literal &amp; and &lt;. So we don't need to re-escape.
        # We just need to make sure \n is written as \n
        safe_text = text.replace('\n', '\\n')
        f.write(f'    <string name="{name}">{safe_text}</string>\n')
        
    f.write('</resources>\n')

