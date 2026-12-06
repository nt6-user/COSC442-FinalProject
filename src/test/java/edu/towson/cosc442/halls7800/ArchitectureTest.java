package edu.towson.cosc442.halls7800;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(
        packages = "edu.towson.cosc442.halls7800",
        importOptions = ImportOption.DoNotIncludeTests.class
)
class ArchitectureTest {

    @ArchTest
    static final ArchRule gameRulesMustNotDependOnJavaFx = noClasses()
            .that().resideInAnyPackage(
                    "edu.towson.cosc442.halls7800.engine..",
                    "edu.towson.cosc442.halls7800.world..",
                    "edu.towson.cosc442.halls7800.gen..",
                    "edu.towson.cosc442.halls7800.entity..",
                    "edu.towson.cosc442.halls7800.combat..",
                    "edu.towson.cosc442.halls7800.effect..",
                    "edu.towson.cosc442.halls7800.item..",
                    "edu.towson.cosc442.halls7800.quest..",
                    "edu.towson.cosc442.halls7800.progression..",
                    "edu.towson.cosc442.halls7800.persist..",
                    "edu.towson.cosc442.halls7800.util..")
            .should().dependOnClassesThat().resideInAnyPackage("javafx..");
}
