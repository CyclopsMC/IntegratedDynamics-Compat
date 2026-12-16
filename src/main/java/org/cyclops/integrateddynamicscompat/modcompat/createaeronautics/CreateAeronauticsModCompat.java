package org.cyclops.integrateddynamicscompat.modcompat.createaeronautics;

import org.cyclops.cyclopscore.modcompat.ICompatInitializer;
import org.cyclops.cyclopscore.modcompat.IModCompat;
import org.cyclops.integrateddynamicscompat.Reference;

/**
 * Mod compat for Sable, which is used by mods such as Create Aeronautics.
 * @author rubensworks
 *
 */
public class CreateAeronauticsModCompat implements IModCompat {

    @Override
    public String getId() {
        return Reference.MOD_SABLE;
    }

    @Override
    public boolean isEnabledDefault() {
        return true;
    }

    @Override
    public String getComment() {
        return "Sable support, which is used by mods such as Create Aeronautics.";
    }

    @Override
    public ICompatInitializer createInitializer() {
        return new CreateAeronauticsInitializer();
    }

}
