# ShieldSoundFix Plugin

## What This Plugin Does

Fixes the shield sound and durability bug that occurs when `skip-vanilla-damage-tick-when-shield-blocked: true` is enabled in Paper 1.21.3+.

**Problems it fixes:**
- ✅ Restores the shield block sound (no more air whoosh)
- ✅ Makes shields take durability damage properly when hit
- ✅ Plays shield break sound when shield durability reaches 0

## How to Build

### Option 1: Using Maven (Recommended)
```bash
cd ShieldSoundFix
mvn clean package
```

The compiled plugin will be in `target/ShieldSoundFix-1.0.0.jar`

### Option 2: Manual Compilation
```bash
# Download Paper API
wget https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/1.21.3-R0.1-SNAPSHOT/paper-api-1.21.3-R0.1-20241203.213456-121.jar -O paper-api.jar

# Compile
javac -cp paper-api.jar -d out src/main/java/com/shieldsoundfix/ShieldSoundFix.java

# Copy plugin.yml
cp src/main/resources/plugin.yml out/

# Create JAR
cd out && jar cvf ../ShieldSoundFix.jar * && cd ..
```

## Installation

1. Build the plugin using one of the methods above
2. Place `ShieldSoundFix.jar` in your server's `plugins/` folder
3. Make sure `skip-vanilla-damage-tick-when-shield-blocked: true` is set in `paper-global.yml`
4. Restart your server
5. Test shield blocking - you should now hear proper sounds and see durability damage!

## Requirements

- Paper 1.21+ (tested on 1.21.3+)
- Java 21
- `skip-vanilla-damage-tick-when-shield-blocked: true` in paper-global.yml

## How It Works

The plugin listens for entity damage events and checks if a player is blocking with a shield. When detected, it:
1. Plays the proper `ITEM_SHIELD_BLOCK` sound effect
2. Applies 1 durability damage to the shield
3. Plays the break sound and removes the shield if durability reaches 0

This compensates for Paper's bug where these effects don't trigger when the damage tick is skipped.

## Credits

Created to fix Paper issue #11761
Created by choice21.site
Yes this README was made by ChatGPT. I dont care how you feel it gets the job done.