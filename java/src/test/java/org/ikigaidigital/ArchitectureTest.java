package org.ikigaidigital;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

class ArchitectureTest {
    private static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(new ImportOption.DoNotIncludeTests())
            .importPackages("org.ikigaidigital");

    @Test
    void packagesDoNotDependOnEachOtherInCircles() {
        slices().matching("org.ikigaidigital.(*)..").should().beFreeOfCycles().check(CLASSES);
        slices().matching("org.ikigaidigital.timedeposit.(*)..").should().beFreeOfCycles().check(CLASSES);
        slices().matching("org.ikigaidigital.withdrawal.(*)..").should().beFreeOfCycles().check(CLASSES);
    }

    @Test
    void withdrawalsKnowNothingAboutTimeDeposits() {
        noClasses().that().resideInAPackage("..withdrawal..")
                .should().dependOnClassesThat().resideInAPackage("..timedeposit..")
                .check(CLASSES);
    }

    @Test
    void onlyTheControllerPackageKnowsTheApi() {
        noClasses().that().resideOutsideOfPackage("..controller..")
                .should().dependOnClassesThat().resideInAPackage("..controller..")
                .check(CLASSES);
    }

    @Test
    void controllersReachTheDatabaseOnlyThroughAService() {
        noClasses().that().resideInAPackage("..controller..")
                .should().dependOnClassesThat().resideInAPackage("..repository..")
                .check(CLASSES);
    }
}
