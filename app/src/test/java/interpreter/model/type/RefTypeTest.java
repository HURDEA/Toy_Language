package interpreter.model.type;

import interpreter.model.value.RefValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class RefTypeTest {
    @Test
    void nestedReferenceTypesCompareTheirInnerTypesRecursively() {
        RefType nestedReference = new RefType(new RefType(new IntType()));

        assertEquals(new RefType(new RefType(new IntType())), nestedReference);
        assertNotEquals(new RefType(new IntType()), nestedReference);
    }

    @Test
    void defaultValueUsesNullAddressAndInnerType() {
        RefType type = new RefType(new IntType());

        assertEquals(new RefValue(0, new IntType()), type.defaultValue());
    }
}
