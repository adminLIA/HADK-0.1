package ingenias.editor.filters;

import java.util.Hashtable;
import java.util.Set;
import java.util.Vector;

public class DiagramFilter {

    public Hashtable<String, Vector<String>> getCurrentAllowedRelationships() {
        return currentAllowedRelationships;
    }

    public void setCurrentAllowedRelationships(
        Hashtable<String, Vector<String>> currentAllowedRelationships) {
        this.currentAllowedRelationships = currentAllowedRelationships;
    }

    private Hashtable<String, Vector<String>> currentAllowedEntities=new Hashtable<String, Vector<String>>();
    private Hashtable<String, Vector<String>> currentAllowedRelationships=new Hashtable<String, Vector<String>>();
    private String name;

    public DiagramFilter() {

    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Hashtable<String, Vector<String>> getCurrentAllowedEntities() {
        return currentAllowedEntities;
    }

    public void setCurrentAllowedEntities(
        Hashtable<String, Vector<String>> currentAllowedEntities) {
        this.currentAllowedEntities = currentAllowedEntities;
    }

    /**
     * Attributes the edition dialog does not show with this profile, by type
     * (an entity, a relationship or a role of a relationship, as
     * "OHasMembersourceRole"); a type also hides those of its supertypes.
     */
    private final java.util.Map<String, Set<String>> hiddenAttributes = new java.util.HashMap<>();

    public void hideAttribute(String type, String attribute) {
        hiddenAttributes.computeIfAbsent(type, k -> new java.util.HashSet<>()).add(attribute);
    }

    /** Whether the edition dialog hides an attribute of an element of this class (or of a subclass of its type). */
    public boolean isHiddenAttribute(Class<?> elementClass, String attribute) {
        for (Class<?> c = elementClass; c != null && c != Object.class; c = c.getSuperclass()) {
            Set<String> hidden = hiddenAttributes.get(c.getSimpleName());
            if (hidden != null && hidden.contains(attribute))
                return true;
        }
        return false;
    }

    /**
     * The values the edition dialog offers for an attribute with this profile,
     * by type (an entity or a relationship): the performatives (SpeechAct) of
     * its platform. A type also gives them to its subtypes.
     */
    private final java.util.Map<String, java.util.Map<String, java.util.List<String>>> attributeValues =
        new java.util.HashMap<>();

    public void setAttributeValues(String type, String attribute, java.util.List<String> values) {
        attributeValues.computeIfAbsent(type, k -> new java.util.HashMap<>()).put(attribute, java.util.List.copyOf(values));
    }

    /** The values of an attribute of an element of this class with this profile, or null if any value goes. */
    public java.util.List<String> attributeValues(Class<?> elementClass, String attribute) {
        for (Class<?> c = elementClass; c != null && c != Object.class; c = c.getSuperclass()) {
            java.util.Map<String, java.util.List<String>> values = attributeValues.get(c.getSimpleName());
            if (values != null && values.containsKey(attribute))
                return values.get(attribute);
        }
        return null;
    }

    public boolean isValidEntity(String diagramType, String entityType) {
        if (this.currentAllowedEntities.containsKey(diagramType)) {
            return this.currentAllowedEntities.get(diagramType).contains(entityType);
        }
        return false;
    }
    public boolean isValidRelationship(String diagramType, String relationshipType) {
        if (this.currentAllowedRelationships.containsKey(diagramType)) {
            return this.currentAllowedRelationships.get(diagramType).contains(relationshipType);
        }
        return false;
    }

    /**
     * Connection rules of the relationships of each diagram type:
     * diagram → relationship → {source types, target types}. A relationship
     * with rules only joins a source of the types of one rule with a target of
     * the types of that rule; one without rules joins what the metamodel admits.
     */
    private Hashtable<String, Hashtable<String, Vector<String[][]>>> connections =
        new Hashtable<String, Hashtable<String, Vector<String[][]>>>();

    public void addConnection(String diagramType, String relationshipType, String[] sources, String[] targets) {
        connections.computeIfAbsent(diagramType, k -> new Hashtable<String, Vector<String[][]>>())
                   .computeIfAbsent(relationshipType, k -> new Vector<String[][]>())
                   .add(new String[][] {sources, targets});
    }

    /** The connection rules of a relationship in a diagram type ({sources, targets}); empty without rules. */
    public Vector<String[][]> getConnections(String diagramType, String relationshipType) {
        Hashtable<String, Vector<String[][]>> rules = connections.get(diagramType);
        Vector<String[][]> result = rules == null ? null : rules.get(relationshipType);
        return result == null ? new Vector<String[][]>() : result;
    }

    /**
     * Whether a relationship of a diagram type can join a source of a type with
     * a target of another one: always, if the relationship has no rules.
     */
    public boolean isValidConnection(String diagramType, String relationshipType, String sourceType, String targetType) {
        Vector<String[][]> rules = getConnections(diagramType, relationshipType);
        if (rules.isEmpty())
            return true;
        for (String[][] rule : rules)
            if (contains(rule[0], sourceType) && contains(rule[1], targetType))
                return true;
        return false;
    }

    /**
     * Whether an element of a type can be at an end ("source" or "target") of a
     * relationship of a diagram type: always, if the relationship has no rules.
     */
    public boolean isValidEnd(String diagramType, String relationshipType, String end, String entityType) {
        Vector<String[][]> rules = getConnections(diagramType, relationshipType);
        if (rules.isEmpty())
            return true;
        for (String[][] rule : rules)
            if (contains("source".equals(end) ? rule[0] : rule[1], entityType))
                return true;
        return false;
    }

    private static boolean contains(String[] types, String type) {
        for (String t : types)
            if (t.equals(type))
                return true;
        return false;
    }

    public boolean isValidDiagram(String diagramType) {
        return (this.currentAllowedRelationships.containsKey(diagramType) || this.currentAllowedEntities.containsKey(diagramType));
    }

    public String toString() {
        Set<String> keys = currentAllowedEntities.keySet();
        StringBuffer filter = new StringBuffer();
        filter.append("filter " + name + " ------>");
        for (String key : keys) {
            filter.append("diagram " + key + ":");
            for (String entity : currentAllowedEntities.get(key)) {
                filter.append(entity + ",");
            }
            filter.append("\n");
        }
        return filter.toString();
    }

    public boolean equals(Object object) {
        if (object instanceof DiagramFilter) {
            DiagramFilter target = (DiagramFilter)object;
            return target.name.equals(name) &&
                   currentAllowedEntities.equals(target.getCurrentAllowedEntities()) &&
                   currentAllowedRelationships.equals(target.getCurrentAllowedRelationships());
        }
        return super.equals(object);
    }

}
