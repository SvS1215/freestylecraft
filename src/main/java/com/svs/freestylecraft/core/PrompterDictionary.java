package com.svs.freestylecraft.core;

import java.util.*;

public class PrompterDictionary {
    public static Queue<String> generateLines(Difficulty difficulty) {
        List<String> lines = new ArrayList<>();
        switch (difficulty) {
            case EASY -> {
                lines.add("Я тут стою, у руці мій меч");
                lines.add("Іду вперед, не втечу від зустріч");
                lines.add("Б'ю в самий біт, як крутий кіт");
                lines.add("Мій теплий світ, тобі привіт");
                lines.add("Проста рима, чистий звук");
                lines.add("Я тримаю мікрофон без мук");
            }
            case NORMAL -> {
                lines.add("Виходжу в ніч, мій флоу як криця");
                lines.add("Крипер шипить, та він мене боїться");
                lines.add("В ритмі б'ється серце, кубики летять");
                lines.add("Сьогодні всі моби будуть тут мовчать");
                lines.add("Збираю алмази, кую свій біт");
                lines.add("На цьому сервері я — головний хіт");
            }
            case HARD -> {
                lines.add("Спускаюсь в Глибоку Темряву, де тиша ріже слух");
                lines.add("Навіть сліпий Варден відчуває мій незламний дух");
                lines.add("Мій речитатив — це зачарований незеритовий шквал");
                lines.add("Дракон Краю в небі, та я ламаю цей фінал");
                lines.add("Синхронізація біта на рівні квантових частот");
                lines.add("Ніхто не витримає темпу цих залізних нот");
            }
        }
        return new LinkedList<>(lines);
    }
}
