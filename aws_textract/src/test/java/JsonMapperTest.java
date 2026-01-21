/*
 * Aws Textract Extension for Krista
 * Copyright (C) 2025 Krista Software
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>. 
 */

import app.krista.extensions.essentials.ocr.aws_textract.impl.mapper.JsonMapper;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive test suite for JsonMapper utility class
 */
public class JsonMapperTest {

    @Test
    @DisplayName("Convert object to JSON string")
    public void testToJson_SimpleObject_ReturnsJsonString() {
        // Given
        TestPerson person = new TestPerson("John Doe", 30, "john@example.com");
        
        // When
        String json = JsonMapper.toJson(person);
        
        // Then
        assertNotNull(json);
        assertTrue(json.contains("John Doe"));
        assertTrue(json.contains("30"));
        assertTrue(json.contains("john@example.com"));
    }

    @Test
    @DisplayName("Convert null object to JSON")
    public void testToJson_NullObject_ReturnsNull() {
        // When
        String json = JsonMapper.toJson(null);
        
        // Then
        assertEquals("null", json);
    }

    @Test
    @DisplayName("Convert empty object to JSON")
    public void testToJson_EmptyObject_ReturnsEmptyJson() {
        // Given
        TestPerson emptyPerson = new TestPerson(null, 0, null);
        
        // When
        String json = JsonMapper.toJson(emptyPerson);
        
        // Then
        assertNotNull(json);
        assertTrue(json.contains("null") || json.contains("0"));
    }

    @Test
    @DisplayName("Convert list to JSON")
    public void testToJson_List_ReturnsJsonArray() {
        // Given
        List<TestPerson> people = new ArrayList<>();
        people.add(new TestPerson("John", 30, "john@example.com"));
        people.add(new TestPerson("Jane", 25, "jane@example.com"));
        
        // When
        String json = JsonMapper.toJson(people);
        
        // Then
        assertNotNull(json);
        assertTrue(json.contains("John"));
        assertTrue(json.contains("Jane"));
        assertTrue(json.startsWith("["));
        assertTrue(json.endsWith("]"));
    }

    @Test
    @DisplayName("Convert map to JSON")
    public void testToJson_Map_ReturnsJsonObject() {
        // Given
        Map<String, Object> map = new HashMap<>();
        map.put("name", "John Doe");
        map.put("age", 30);
        map.put("active", true);
        
        // When
        String json = JsonMapper.toJson(map);
        
        // Then
        assertNotNull(json);
        assertTrue(json.contains("John Doe"));
        assertTrue(json.contains("30"));
        assertTrue(json.contains("true"));
    }

    @Test
    @DisplayName("Parse JSON string to object using Class")
    public void testFromJson_StringToClass_ReturnsObject() {
        // Given
        String json = "{\"name\":\"John Doe\",\"age\":30,\"email\":\"john@example.com\"}";
        
        // When
        TestPerson person = JsonMapper.fromJson(json, TestPerson.class);
        
        // Then
        assertNotNull(person);
        assertEquals("John Doe", person.name);
        assertEquals(30, person.age);
        assertEquals("john@example.com", person.email);
    }

    @Test
    @DisplayName("Parse JSON string to list using Type")
    public void testFromJson_StringToList_ReturnsList() {
        // Given
        String json = "[{\"name\":\"John\",\"age\":30,\"email\":\"john@example.com\"}," +
                      "{\"name\":\"Jane\",\"age\":25,\"email\":\"jane@example.com\"}]";
        Type listType = new TypeToken<ArrayList<TestPerson>>(){}.getType();
        
        // When
        List<TestPerson> people = JsonMapper.fromJson(json, listType);
        
        // Then
        assertNotNull(people);
        assertEquals(2, people.size());
        assertEquals("John", people.get(0).name);
        assertEquals("Jane", people.get(1).name);
    }

    @Test
    @DisplayName("Parse JsonObject to Class")
    public void testFromJson_JsonObjectToClass_ReturnsObject() {
        // Given
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("name", "John Doe");
        jsonObject.addProperty("age", 30);
        jsonObject.addProperty("email", "john@example.com");
        
        // When
        TestPerson person = JsonMapper.fromJson(jsonObject, TestPerson.class);
        
        // Then
        assertNotNull(person);
        assertEquals("John Doe", person.name);
        assertEquals(30, person.age);
        assertEquals("john@example.com", person.email);
    }

    @Test
    @DisplayName("Parse empty JSON string")
    public void testFromJson_EmptyJsonString_ReturnsNull() {
        // Given
        String json = "{}";
        
        // When
        TestPerson person = JsonMapper.fromJson(json, TestPerson.class);
        
        // Then
        assertNotNull(person);
        assertNull(person.name);
        assertEquals(0, person.age);
        assertNull(person.email);
    }

    @Test
    @DisplayName("Parse null JSON string")
    public void testFromJson_NullJsonString_ReturnsNull() {
        // Given
        String json = "null";
        
        // When
        TestPerson person = JsonMapper.fromJson(json, TestPerson.class);
        
        // Then
        assertNull(person);
    }

    @Test
    @DisplayName("Round trip conversion - object to JSON and back")
    public void testRoundTrip_ObjectToJsonAndBack_PreservesData() {
        // Given
        TestPerson original = new TestPerson("John Doe", 30, "john@example.com");
        
        // When
        String json = JsonMapper.toJson(original);
        TestPerson restored = JsonMapper.fromJson(json, TestPerson.class);
        
        // Then
        assertNotNull(restored);
        assertEquals(original.name, restored.name);
        assertEquals(original.age, restored.age);
        assertEquals(original.email, restored.email);
    }

    @Test
    @DisplayName("Round trip conversion - list to JSON and back")
    public void testRoundTrip_ListToJsonAndBack_PreservesData() {
        // Given
        List<TestPerson> originalList = new ArrayList<>();
        originalList.add(new TestPerson("John", 30, "john@example.com"));
        originalList.add(new TestPerson("Jane", 25, "jane@example.com"));
        
        Type listType = new TypeToken<ArrayList<TestPerson>>(){}.getType();
        
        // When
        String json = JsonMapper.toJson(originalList);
        List<TestPerson> restoredList = JsonMapper.fromJson(json, listType);
        
        // Then
        assertNotNull(restoredList);
        assertEquals(2, restoredList.size());
        assertEquals("John", restoredList.get(0).name);
        assertEquals("Jane", restoredList.get(1).name);
    }

    @Test
    @DisplayName("Parse JSON with special characters")
    public void testFromJson_JsonWithSpecialCharacters_HandlesCorrectly() {
        // Given
        String json = "{\"name\":\"John \\\"The Boss\\\" Doe\",\"age\":30,\"email\":\"john@example.com\"}";
        
        // When
        TestPerson person = JsonMapper.fromJson(json, TestPerson.class);
        
        // Then
        assertNotNull(person);
        assertTrue(person.name.contains("The Boss"));
    }

    @Test
    @DisplayName("Convert complex nested object to JSON")
    public void testToJson_NestedObject_ReturnsNestedJson() {
        // Given
        TestAddress address = new TestAddress("123 Main St", "New York", "10001");
        TestPersonWithAddress person = new TestPersonWithAddress("John Doe", 30, address);
        
        // When
        String json = JsonMapper.toJson(person);
        
        // Then
        assertNotNull(json);
        assertTrue(json.contains("John Doe"));
        assertTrue(json.contains("123 Main St"));
        assertTrue(json.contains("New York"));
        assertTrue(json.contains("10001"));
    }

    @Test
    @DisplayName("Parse complex nested JSON to object")
    public void testFromJson_NestedJson_ReturnsNestedObject() {
        // Given
        String json = "{\"name\":\"John Doe\",\"age\":30," +
                     "\"address\":{\"street\":\"123 Main St\",\"city\":\"New York\",\"zip\":\"10001\"}}";
        
        // When
        TestPersonWithAddress person = JsonMapper.fromJson(json, TestPersonWithAddress.class);
        
        // Then
        assertNotNull(person);
        assertEquals("John Doe", person.name);
        assertNotNull(person.address);
        assertEquals("123 Main St", person.address.street);
        assertEquals("New York", person.address.city);
        assertEquals("10001", person.address.zip);
    }

    @Test
    @DisplayName("Parse empty list JSON")
    public void testFromJson_EmptyListJson_ReturnsEmptyList() {
        // Given
        String json = "[]";
        Type listType = new TypeToken<ArrayList<TestPerson>>(){}.getType();
        
        // When
        List<TestPerson> people = JsonMapper.fromJson(json, listType);
        
        // Then
        assertNotNull(people);
        assertTrue(people.isEmpty());
    }

    // Test helper classes
    private static class TestPerson {
        String name;
        int age;
        String email;

        TestPerson(String name, int age, String email) {
            this.name = name;
            this.age = age;
            this.email = email;
        }
    }

    private static class TestAddress {
        String street;
        String city;
        String zip;

        TestAddress(String street, String city, String zip) {
            this.street = street;
            this.city = city;
            this.zip = zip;
        }
    }

    private static class TestPersonWithAddress {
        String name;
        int age;
        TestAddress address;

        TestPersonWithAddress(String name, int age, TestAddress address) {
            this.name = name;
            this.age = age;
            this.address = address;
        }
    }
}

