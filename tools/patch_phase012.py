#!/usr/bin/env python3
"""Phase 0-2 code propagation: native bridges, JEI, update checker, FTB Quests.

Applies the root-tree integration/UpdateChecker changes to all version trees.
Fabric trees also get FabricTransferBridge; NeoForge trees get the
ClientNetwork hook instead of a Fabric client entrypoint.
"""
import pathlib, shutil

ROOT = pathlib.Path(".")
TREES = {
    "root": (ROOT, True),
    "fabric-1.21.4": (ROOT / "fabric-1.21.4", True),
    "fabric-1.21.5": (ROOT / "fabric-1.21.5", True),
    "fabric-1.21.8": (ROOT / "fabric-1.21.8", True),
    "fabric-1.21.10": (ROOT / "fabric-1.21.10", True),
    "fabric-1.21.11": (ROOT / "fabric-1.21.11", True),
    "fabric-26.1.2": (ROOT / "fabric-26.1.2", True),
    "fabric-26.2": (ROOT / "fabric-26.2", True),
    "fabric-26.3": (ROOT / "fabric-26.3", True),
    "fabric-26.4.1": (ROOT / "fabric-26.4.1", True),
    "neoforge": (ROOT / "neoforge", False),
    "neoforge-21.4": (ROOT / "neoforge-21.4", False),
    "neoforge-21.5": (ROOT / "neoforge-21.5", False),
    "neoforge-21.8": (ROOT / "neoforge-21.8", False),
    "neoforge-21.10": (ROOT / "neoforge-21.10", False),
    "neoforge-21.11": (ROOT / "neoforge-21.11", False),
    "neoforge-26.1": (ROOT / "neoforge-26.1", False),
    "neoforge-26.2": (ROOT / "neoforge-26.2", False),
    "neoforge-26.3": (ROOT / "neoforge-26.3", False),
    "neoforge26": (ROOT / "neoforge26", False),
}

def patch_mod_integration(base, is_fabric):
    p = base / "src/main/java/net/smartinfrastructure/ModIntegration.java"
    t = p.read_text()
    if "FTB_QUESTS_PRESENT" in t:
        return
    t = t.replace("    public static boolean SECURITYCRAFT_PRESENT;\n",
                  "    public static boolean SECURITYCRAFT_PRESENT;\n    public static boolean FTB_QUESTS_PRESENT;\n", 1)
    t = t.replace('            {"securitycraft", "SecurityCraft (security interop planned)"},\n',
                  '            {"securitycraft", "SecurityCraft (security interop planned)"},\n'
                  '            {"ftbquests", "FTB Quests (quest integration)"},\n', 1)
    t = t.replace('                    case "securitycraft" -> SECURITYCRAFT_PRESENT = true;\n',
                  '                    case "securitycraft" -> SECURITYCRAFT_PRESENT = true;\n'
                  '                    case "ftbquests" -> FTB_QUESTS_PRESENT = true;\n', 1)
    assert "FTB_QUESTS_PRESENT" in t, p
    tail = ('        SmartInfrastructure.LOGGER.info("Integration check done (standalone mode is fully supported).");\n'
            '        net.smartinfrastructure.integration.NativeBridges.init();\n'
            '        net.smartinfrastructure.integration.JeiIntegration.register();\n')
    if is_fabric:
        tail += '        net.smartinfrastructure.integration.FabricTransferBridge.init();\n'
    t = t.replace(
        '        SmartInfrastructure.LOGGER.info("Integration check done (standalone mode is fully supported).");\n',
        tail, 1)
    p.write_text(t)
    print("ModIntegration patched", base)

def main():
    for name, (base, is_fabric) in TREES.items():
        if name == "root":
            continue
        # Copy integration + UpdateChecker sources.
        dest = base / "src/main/java/net/smartinfrastructure"
        shutil.copytree(ROOT / "src/main/java/net/smartinfrastructure/integration",
                        dest / "integration", dirs_exist_ok=True)
        shutil.copy(ROOT / "src/main/java/net/smartinfrastructure/UpdateChecker.java",
                    dest / "UpdateChecker.java")
        if is_fabric:
            # FabricTransferBridge lives only in fabric trees.
            pass  # copied above via dirs_exist_ok? No: source integration dir includes it.
        else:
            # Remove FabricTransferBridge from NeoForge trees (not copied if source excluded below).
            (dest / "integration/FabricTransferBridge.java").unlink(missing_ok=True)
        patch_mod_integration(base, is_fabric)
        # Client hook: update checker.
        if is_fabric:
            for rel in ["src/client/java/net/smartinfrastructure/client/SmartInfrastructureClient.java",
                        "src/client/java/net/smartinfrastructure/client/ClientModInitializer.java"]:
                cp = base / rel
                if not cp.exists():
                    continue
                ct = cp.read_text()
                if "UpdateChecker.check()" not in ct:
                    ct = ct.replace("    public void onInitializeClient() {",
                                    "    public void onInitializeClient() {\n        net.smartinfrastructure.UpdateChecker.check();", 1)
                    cp.write_text(ct)
                    print("client hook", cp)
        else:
            cp = base / "src/main/java/net/smartinfrastructure/client/ClientNetwork.java"
            ct = cp.read_text()
            if "UpdateChecker.check()" not in ct:
                ct = ct.replace("    public static void registerClient(PayloadRegistrar registrar) {",
                                "    public static void registerClient(PayloadRegistrar registrar) {\n        net.smartinfrastructure.UpdateChecker.check();", 1)
                cp.write_text(ct)
                print("client hook", cp)

if __name__ == "__main__":
    main()
