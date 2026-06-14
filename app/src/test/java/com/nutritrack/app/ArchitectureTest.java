package com.nutritrack.app;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.library.freeze.FreezingArchRule;

import org.junit.BeforeClass;
import org.junit.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

public class ArchitectureTest {

    private static JavaClasses appClasses;

    @BeforeClass
    public static void importClasses() {
        // DoNotIncludeTests does not recognize Android Gradle's *UnitTest/* intermediates path,
        // so we use a custom filter keyed on that path segment.
        appClasses = new ClassFileImporter()
                .withImportOption(location -> !location.contains("UnitTest"))
                .importPackages("com.nutritrack.app");
    }

    // ─── Layer Access Rules ──────────────────────────────────────────────────

    @Test
    public void ui_should_not_directly_access_db() {
        FreezingArchRule.freeze(noClasses()
                .that().resideInAPackage("..ui..")
                .should().accessClassesThat().resideInAPackage("..db.."))
                .check(appClasses);
    }

    @Test
    public void repository_should_not_access_ui() {
        FreezingArchRule.freeze(noClasses()
                .that().resideInAPackage("..repository..")
                .should().accessClassesThat().resideInAPackage("..ui.."))
                .check(appClasses);
    }

    @Test
    public void service_should_not_access_ui() {
        noClasses()
                .that().resideInAPackage("..service..")
                .should().accessClassesThat().resideInAPackage("..ui..")
                .check(appClasses);
    }

    @Test
    public void db_should_not_access_ui() {
        noClasses()
                .that().resideInAPackage("..db..")
                .should().accessClassesThat().resideInAPackage("..ui..")
                .check(appClasses);
    }

    // ─── Naming Convention Rules ─────────────────────────────────────────────

    @Test
    public void ui_classes_should_follow_naming_conventions() {
        classes()
                .that().resideInAPackage("..ui..").and().areTopLevelClasses()
                .should().haveSimpleNameEndingWith("Activity")
                .orShould().haveSimpleNameEndingWith("Adapter")
                .orShould().haveSimpleNameEndingWith("Fragment")
                .orShould().haveSimpleNameEndingWith("Checker")
                .check(appClasses);
    }

    @Test
    public void db_classes_should_follow_naming_conventions() {
        // Scoped to exact package only — db.migrations has its own rule below
        classes()
                .that().resideInAPackage("com.nutritrack.app.db").and().areTopLevelClasses()
                .should().haveSimpleNameEndingWith("Dao")
                .orShould().haveSimpleNameEndingWith("Database")
                .orShould().haveSimpleNameEndingWith("Provider")
                .orShould().haveSimpleNameEndingWith("Migration")
                .orShould().haveSimpleNameEndingWith("Runner")
                .orShould().haveSimpleNameEndingWith("Registry")
                .orShould().haveSimpleNameEndingWith("MigrationException")
                .orShould().haveSimpleNameEndingWith("MigrationHistoryEntry")
                .check(appClasses);
    }

    @Test
    public void db_migration_classes_should_follow_naming_conventions() {
        classes()
                .that().resideInAPackage("com.nutritrack.app.db.migrations").and().areTopLevelClasses()
                .should().haveSimpleNameStartingWith("V")
                .check(appClasses);
    }

    @Test
    public void repository_classes_should_follow_naming_conventions() {
        classes()
                .that().resideInAPackage("..repository..").and().areTopLevelClasses()
                .should().haveSimpleNameEndingWith("Repository")
                .check(appClasses);
    }

    @Test
    public void service_classes_should_follow_naming_conventions() {
        classes()
                .that().resideInAPackage("..service..").and().areTopLevelClasses()
                .should().haveSimpleNameEndingWith("Service")
                .orShould().haveSimpleNameEndingWith("Calculator")
                .orShould().haveSimpleNameEndingWith("Parser")
                .check(appClasses);
    }
}
