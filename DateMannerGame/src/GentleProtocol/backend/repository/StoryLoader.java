package GentleProtocol.backend.repository;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class StoryLoader {

    public static class Scene {
        public final String id;
        public final String speaker;
        public final String dialogue;
        public final String bg;
        public final String nextId;
        public final boolean isBranch;

        public Scene(String id, String speaker, String dialogue, String bg, String nextId, boolean isBranch) {
            this.id = id;
            this.speaker = speaker;
            this.dialogue = dialogue;
            this.bg = bg;
            this.nextId = nextId;
            this.isBranch = isBranch;
        }
    }

    public static class Choice {
        public final String id;
        public String prompt = "";
        public String explanation = "";
        public final List<String> options = new ArrayList<>();
        public final List<String> nextScenes = new ArrayList<>();
        public int correctNum = 1;

        public Choice(String id) {
            this.id = id;
        }
    }

    public static class DayData {
        public final List<List<Scene>> events = new ArrayList<>();
        public final List<Integer> choiceEventIndexes = new ArrayList<>();
        public final List<Choice> choices = new ArrayList<>();
        public final Map<String, Scene> allScenes = new LinkedHashMap<>();
    }

   public static DayData load(int day) {
    return load(
        "src/GentleProtocol/backend/data/scenario.txt",
        "src/GentleProtocol/backend/data/choices.txt",
        day
    );
}

    public static DayData load(String scenarioPath, String choicesPath, int day) {
        Map<String, Choice> choiceMap = parseChoices(choicesPath, day);
        return parseScenario(scenarioPath, day, choiceMap);
    }

    private static Map<String, Choice> parseChoices(String path, int day) {
        Map<String, Choice> map = new LinkedHashMap<>();
        String prefix = "C" + day + "_";

        try (BufferedReader br = new BufferedReader(
            new InputStreamReader(new FileInputStream(path), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                String[] p = line.split("\\|", -1);
                if (p.length < 4 || !p[0].startsWith(prefix)) continue;

                Choice c = map.computeIfAbsent(p[0], Choice::new);
                int num = Integer.parseInt(p[1]);

                if (num == 0) {
                    c.prompt = p[2];
                    c.explanation = p[3];
                } else if (p.length >= 5) {
                    c.options.add(p[2]);
                    c.nextScenes.add(p[4]);
                    if (Integer.parseInt(p[3]) > 0) {
                        c.correctNum = num;
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("choices.txt 로드 실패: " + e.getMessage(), e);
        }
        return map;
    }

    private static DayData parseScenario(String path, int day, Map<String, Choice> choiceMap) {
        DayData data = new DayData();
        Map<Integer, List<Scene>> eventMap = new TreeMap<>();
        String prefix = "S" + day + "_";

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(path), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                String[] p = line.split("\\|", -1);
                if (p.length < 5 || !p[0].startsWith(prefix)) continue;

                String[] tokens = p[0].split("_");
                int eventNum = Integer.parseInt(tokens[1]);
                boolean isBranch = tokens.length >= 4;

                Scene scene = new Scene(p[0], p[1], p[2], p[3], p[4], isBranch);
                data.allScenes.put(scene.id, scene);

                if (!isBranch) {
                    eventMap.computeIfAbsent(eventNum, k -> new ArrayList<>()).add(scene);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("scenario.txt 로드 실패: " + e.getMessage(), e);
        }

        int idx = 0;
        for (List<Scene> list : eventMap.values()) {
            data.events.add(list);
            String lastNext = list.get(list.size() - 1).nextId;
            if (choiceMap.containsKey(lastNext)) {
                data.choiceEventIndexes.add(idx);
                data.choices.add(choiceMap.get(lastNext));
            }
            idx++;
        }
        return data;
    }
}