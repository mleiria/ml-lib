package pt.mleiria.core;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.logging.Logger;

/**
 * Utils class that uses Jackson implementation for conversions between JSON and Java objects.
 */
public final class JacksonUtils {
    private static final Logger LOGGER = Logger.getLogger(JacksonUtils.class.getName());

    private JacksonUtils() {
        throw new IllegalStateException("Utility class");
    }

    public static Function<JsonNode, String> fromJonNodeToStr = JsonNode::textValue;

    /**
     * Converts a Java object to JSON.
     *
     * @param entity       the java object to be converted to json
     * @param defaultValue return this value if the encoding fails
     * @return the java object converted to json
     */
    public static <T> String encode(final T entity, final Supplier<String> defaultValue) {
        try {
            return createObjectMapper().writeValueAsString(entity);
        } catch (JsonProcessingException e) {
            return defaultValue.get();
        }
    }

    /**
     * Converts a Java object to JSON.
     *
     * @param entity the java object to be converted to json
     * @return the java object converted to json
     * @throws JsonProcessingException if some kind of json exception has ocurred
     */
    public static <T> String encode(final T entity) throws JsonProcessingException {
        return createObjectMapper().writeValueAsString(entity);
    }

    /**
     * Converts a Java object to JSON.
     *
     * @param entity the java object to be converted to json
     * @return the java object converted to json or empty string if the encoding fails
     */
    public static <T> Optional<String> optionalEncode(final T entity) {
        try {
            return Optional.of(createObjectMapper().writeValueAsString(entity));
        } catch (JsonProcessingException e) {
            LOGGER.warning(e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Converts JSON to a Java object.
     *
     * @param entityAsString the object's JSON string (preceded by its parent)
     * @param clazz          the object's class
     * @return the Java object
     * @throws IOException if some kind of json exception has occurred
     */
    public static <T> T decode(final String entityAsString, final Class<T> clazz) throws IOException {
        return createObjectMapper().readValue(entityAsString, clazz);
    }

    public static <T> Optional<T> optionalDecode(final String entityAsString, final Class<T> clazz) {
        try {
            return Optional.of(createObjectMapper().readValue(entityAsString, clazz));
        } catch (IOException e) {
            LOGGER.warning(e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Decodes an entity using a type reference
     *
     * @param entityAsString the entity in string format
     * @param clazz          entity class
     * @param <T>            parameterized type
     * @return The entity object
     * @throws IOException if an error occurs
     */
    public static <T> T decode(String entityAsString, TypeReference<T> clazz) throws IOException {
        return createObjectMapper().readValue(entityAsString, clazz);
    }

    /**
     * Reads a Json data and returns the JsonNode rootNode
     *
     * @param jsonData the data in json format
     * @return the root node
     * @throws IOException if there's an error processing the json data
     */
    public static JsonNode readTree(final byte[] jsonData) throws IOException {
        return createObjectMapper().readTree(jsonData);
    }

    /**
     * Reads a Json data and returns the JsonNode rootNode
     *
     * @param jsonData the data in json format
     * @return the root node
     * @throws IOException if there's an error processing the json data
     */
    public static JsonNode readTree(final String jsonData) throws IOException {
        return createObjectMapper().readTree(jsonData);
    }

    public static <T> Optional<T> getMessageValueFromNode(final String value, final Function<String, T> func) {
        try {
            return Optional.of(func.apply(value));
        } catch (IllegalArgumentException e) {
            LOGGER.severe("Attribute error: " + e.getMessage());
            return Optional.empty();
        }
    }

    public static <U> Optional<U> findNodeInMessage(final JsonNode rootNode, final String nodeName,
                                                    final Function<JsonNode, U> func) {
        try {
            final JsonNode jsonNode = rootNode.path(nodeName);
            return
                    jsonNode.isMissingNode()
                            ? Optional.empty()
                            : Optional.of(func.apply(jsonNode));
        } catch (IllegalArgumentException e) {
            LOGGER.severe(e.getMessage());
            return Optional.empty();
        }
    }

    public static <U> Optional<U> findNodeInMessage(final String rootNode, final String nodeName,
                                                    final Function<JsonNode, U> func) {
        try {
            if (getRootNode(rootNode).isPresent()) {
                final JsonNode jsonNode = getRootNode(rootNode).get().path(nodeName);
                return
                        jsonNode.isMissingNode()
                                ? Optional.empty()
                                : Optional.of(func.apply(jsonNode));
            } else {
                return Optional.empty();
            }
        } catch (IllegalArgumentException e) {
            LOGGER.severe(e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Tries to read the json data as json object
     *
     * @param jsonData the json data to read
     * @return Optional of jsonNode if the json data was well parsed or empty if there was an error reading
     * the tree data
     */
    public static Optional<JsonNode> getRootNode(final byte[] jsonData) {
        try {
            return Optional.of(JacksonUtils.readTree(jsonData));
        } catch (IOException e) {
            LOGGER.severe("Error getting Root Node: " + e);
            return Optional.empty();
        }
    }

    /**
     * Tries to read the json data as json object
     *
     * @param jsonData the json data to read
     * @return Optional of jsonNode if the json data was well parsed or empty if there was an error reading
     * the tree data
     */
    public static Optional<JsonNode> getRootNode(final String jsonData) {
        return getRootNode(jsonData.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Retrieves a specific JSON node from a JSON data string.
     *
     * @param jsonData the JSON data string
     * @param nodeName the name of the node to retrieve
     * @return an Optional containing the requested JSON node, or an empty Optional if it cannot be found
     */
    public static Optional<JsonNode> getJsonNode(final String jsonData, final String nodeName) {
        try {
            return Optional.of(JacksonUtils.readTree(jsonData).path(nodeName));
        } catch (IOException e) {
            LOGGER.warning("Error getting JSON node: " + e);
            return Optional.empty();
        }
    }

    /**
     * Retrieves the value of a specified node in the given JSON data.
     *
     * @param jsonData the JSON data to be searched
     * @param nodeName the name of the node to retrieve the value from
     * @return an Optional containing the value of the specified node, or empty if the node does not exist
     */
    public static Optional<String> getJsonValue(final String jsonData, final String nodeName) {
        return getJsonNode(jsonData, nodeName).map(JsonNode::textValue);
    }

    /**
     * Returns a BiPredicate that checks if a given node with a specified value is present in the provided JSON data.
     *
     * @param jsonData the JSON data to search in
     * @return the BiPredicate that checks if the node with the specified value is present
     */
    public static BiPredicate<String, String> isNodePresentWithValue(final String jsonData) {
        return
                (nodeName, nodeValue) ->
                        getJsonNode(jsonData, nodeName).map(JsonNode::textValue)
                                .filter(elem -> elem.equals(nodeValue))
                                .isPresent();

    }


    /**
     * Converts JSON File to a Java object.
     *
     * @param jsonMsgFilePath the JSON File
     * @param objectClass     the object's class
     * @return the Java object
     * @throws IOException if some kind of json exception has occurred
     */
    public static Object convertJsonFileToObject(String jsonMsgFilePath, Class<?> objectClass) throws
            IOException {
        return createObjectMapper().readValue(new File(jsonMsgFilePath), objectClass);
    }

    /**
     * Create JSON Object Mapper.
     *
     * @return
     */
    private static ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, true);

        mapper.configure(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL, true);

        return mapper;
    }
}
