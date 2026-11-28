# App name candidates — for you to pick (M3 gate)

**The gate (all must pass for the final name):**
1. Contains no "Roblox" and no "blox" (and nothing Roblox could read as confusingly similar).
2. A Play Store search shows no existing app with a conflicting/identical name.
3. Reads fine across all 5 launch languages (no unfortunate meaning).
4. The "Ro-" prefix is the community standard (Rolimon's, RoPro) and is tolerated — not required.

Once you pick, the **`applicationId` is locked forever** on first upload — so decide the name first,
then set the id (e.g. `dev.<name>.app`) before the initial release.

## Shortlist (my ranking)

1. **RoWatch** *(current working name — my recommendation)*
   - Says exactly what it does: you *watch* items and get *alerts*. Ties to the bell icon.
   - Risk: "watch" is a common word — check Play for an existing "RoWatch" specifically.

2. **RoAlert** (or **RoAlerts**)
   - Even more on-the-nose for the core feature (alerts). Clean, short.

3. **RoRadar**
   - "On your radar" = tracking items. Memorable, a little more distinctive than "watch."

4. **RoScout**
   - Implies seeking out deals/restocks. Friendly, original.

5. **RoStock**
   - Leans into restock alerts. Downside: "stock" can read as finance/inventory.

## Also-rans (fine, less strong)
RoTracker · RoPulse · RoLookout · RoPrice · RoVault (leans outfits) · RoTide

## What I'd do
Keep **RoWatch** unless the Play search turns up a conflict, then fall to **RoAlert** or **RoRadar**.
Tell me the winner tomorrow and I'll: rename the app label + `applicationId`, regenerate the string
where the name appears, and re-verify. (The name lives in `res/values*/strings.xml` as `app_name`,
`translatable="false"`, plus `applicationId` in `app/build.gradle.kts`.)
