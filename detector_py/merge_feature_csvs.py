import pandas as pd

custom = pd.read_csv("features/all_pattern_features.csv")
pmart  = pd.read_csv("features/all_pattern_features_pmart.csv")

# Ensure same columns
common_cols = list(set(custom.columns) & set(pmart.columns))
custom = custom[common_cols]
pmart  = pmart[common_cols]

merged = pd.concat([custom, pmart], ignore_index=True)

merged.to_csv("features/all_pattern_features_merged.csv", index=False)

print("Merged dataset created")
print("Custom samples:", len(custom))
print("PMART samples :", len(pmart))
print("Total samples :", len(merged))
