package org.cyclops.integrateddynamicscompat.modcompat.createaeronautics;

import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import org.cyclops.cyclopscore.init.IModBase;
import org.cyclops.cyclopscore.init.ModBase;
import org.cyclops.cyclopscore.modcompat.ICompatInitializer;
import org.cyclops.integrateddynamics.core.block.cable.CableRayTraceHandlers;
import org.cyclops.integrateddynamics.core.event.IntegratedDynamicsSetupEvent;
import org.cyclops.integrateddynamicscompat.modcompat.createaeronautics.gametest.GameTestsSable;

/**
 * @author rubensworks
 */
public class CreateAeronauticsInitializer implements ICompatInitializer {

    @Override
    public void initialize() {

    }

    @Override
    public void initialize(IModBase mod) {
        ((ModBase) mod).getModEventBus().addListener(this::setup);
        ((ModBase) mod).getModEventBus().addListener(this::registerGameTests);
    }

    protected void setup(IntegratedDynamicsSetupEvent event) {
        CableRayTraceHandlers.REGISTRY.register(new CableRayTraceHandlerSable());
    }

    protected void registerGameTests(RegisterGameTestsEvent event) {
        event.register(GameTestsSable.class);
    }

}
