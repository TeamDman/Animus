package com.breakinblocks.animusnv.gametest;

import com.breakinblocks.animusnv.gametest.base.AnimusTestRegistrar;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

import com.breakinblocks.animusnv.Animus;
import com.breakinblocks.animusnv.Constants;
import java.lang.reflect.Method;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Constants.Mod.MODID)
public class AnimusGameTestRegistration {
    public AnimusGameTestRegistration(IEventBus modBus) {
        wireGameTests(modBus);
    }

    /**
     * The gametest source set is only on the classpath in development, so it is wired
     * reflectively and quietly skipped in production builds.
     */
    private static void wireGameTests(IEventBus modBus) {
        if (System.getProperty("neoforge.enabledGameTestNamespaces") == null) {
            return;
        }
        try {
            Class<?> registration = Class.forName("com.breakinblocks.animusnv.gametest.AnimusGameTestRegistration");
            Method handler = registration.getMethod("registerTests", RegisterGameTestsEvent.class);
            modBus.addListener(RegisterGameTestsEvent.class, event -> {
                try {
                    handler.invoke(null, event);
                } catch (ReflectiveOperationException t) {
                    Animus.LOGGER.error("Failed to invoke AnimusGameTestRegistration.registerTests", t);
                }
            });
        } catch (ClassNotFoundException expected) {
            // Test source set not on classpath - production build
        } catch (ReflectiveOperationException e) {
            Animus.LOGGER.error("Failed to wire gametest hooks", e);
        }
    }

    public static void registerTests(RegisterGameTestsEvent event) {
        AnimusTestRegistrar r = new AnimusTestRegistrar(event);

        AnimusRitualTests.register(r);
        AnimusRitualRangeTests.register(r);
        AnimusDataTests.register(r);
        AnimusRegressionTests.register(r);
        AnimusTransactionTests.register(r);
        AnimusLifecycleTests.register(r);
        AnimusDynamicTreesTests.register(r);
        registerOptional(r, "com.breakinblocks.animusnv.gametest.AnimusSourceTests");
        registerOptional(r, "com.breakinblocks.animusnv.gametest.AnimusSpellTests");
        registerOptional(r, "com.breakinblocks.animusnv.gametest.AnimusArtificeTests");
        registerOptional(r, "com.breakinblocks.animusnv.gametest.AnimusWitcheryTests");
        registerOptional(r, "com.breakinblocks.animusnv.gametest.AnimusThaumaturgeTests");
        registerOptional(r, "com.breakinblocks.animusnv.gametest.AnimusOccultismTests");
    }

    private static void registerOptional(AnimusTestRegistrar r, String className) {
        try {
            Class.forName(className).getMethod("register", AnimusTestRegistrar.class).invoke(null, r);
        } catch (ClassNotFoundException absent) {
            return;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to register " + className, e);
        }
    }
}
