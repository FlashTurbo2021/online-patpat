package zov.flashturbo2021.client;

import net.lopymine.patpat.client.config.resourcepack.CustomAnimationSettingsConfig;
import java.lang.reflect.Constructor;

public class TestReflection {
    public static void printConstructors() {
        for (Constructor<?> c : CustomAnimationSettingsConfig.class.getConstructors()) {
            System.out.println(c);
        }
    }
}
