import json
import sys

data = json.load(sys.stdin)

prompt = data.get("prompt", "")

print("COPILOT User Prompt:", prompt)
