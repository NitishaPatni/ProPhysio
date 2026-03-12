package utils;

import org.apache.commons.io.FileUtils;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class jsonReader
{
    public static JSONArray testDataArray;

    /** Load JSON */
    public static void loadJson() throws Exception
    {
        String projectRoot = System.getProperty("user.dir");

        File file = new File(projectRoot + "/src/test/resources/testData.json");
        if (!file.exists())
        {
            file = new File(projectRoot + "/testResources/TestData/testData.json");
        }

        if (!file.exists())
        {
            throw new Exception("❌ JSON File Not Found!");
        }

        String jsonString = FileUtils.readFileToString(file, StandardCharsets.UTF_8);
        Object parsedJson = new JSONParser().parse(jsonString);

        if (!(parsedJson instanceof JSONObject jsonObj) || !jsonObj.containsKey("tests"))
        {
            throw new Exception("❌ JSON must contain { \"tests\": [ ... ] }");
        }
        testDataArray = (JSONArray) jsonObj.get("tests");
        System.out.println("✅ Loaded JSON test count: " + testDataArray.size());
    }

    /** Get number of tests */
    public static int getTotalTests()
    {
        return testDataArray.size();
    }

    /** Return string value */
    public static String get(int index, String key)
    {
        JSONObject obj = (JSONObject) testDataArray.get(index);
        if (!obj.containsKey(key)) return "";
        return obj.get(key).toString().trim();
    }

    /** ✅ Return JSONObject for a specific test case */
    public static JSONObject getObject(int index)
    {
        return (JSONObject) testDataArray.get(index);
    }

    /** ✅ Return JSONArray by key */
    public static JSONArray getArray(int index, String key)
    {
        JSONObject obj = (JSONObject) testDataArray.get(index);
        if (!obj.containsKey(key)) return new JSONArray();
        return (JSONArray) obj.get(key);
    }

    /** ✅ Convert JSONArray (["+", "-", "+"]) into Java List<String> */
    public static List<String> getList(int index, String key)
    {
        JSONArray arr = getArray(index, key);
        List<String> list = new ArrayList<>();
        for (Object item : arr) {
            list.add(item.toString());
        }
        return list;
    }

    public static Map<String, Object> getObject(int index, String key)
    {
        try
        {
            JSONObject parent = (JSONObject) testDataArray.get(index);

            // If key is missing
            if (!parent.containsKey(key))
            {
                return null;
            }

            // Get the nested JSON object
            JSONObject obj = (JSONObject) parent.get(key);
            if (obj == null) return null;

            // Convert JSONObject → Java Map<String,Object>
            Map<String, Object> map = new HashMap<>();
            for (Object k : obj.keySet())
            {
                map.put(k.toString(), obj.get(k));
            }
            return map;
        } catch (Exception e)
        {
            return null;
        }
    }

    public static Object getAny(int index, String key)
    {
        try {
            JSONObject parent = (JSONObject) testDataArray.get(index);
            if (!parent.containsKey(key)) return null;
            return parent.get(key);  // may return String or JSONObject
        } catch (Exception e) {
            return null;
        }
    }
}

