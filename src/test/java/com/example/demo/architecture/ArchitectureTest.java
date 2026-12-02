package com.example.demo.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.library.Architectures.LayeredArchitecture;
import java.util.stream.Stream;

/**
 * The order-demo architecture expressed with ArchUnit, approach 1:
 * "one layered architecture per domain + hand-written cross-domain rules".
 * <p>
 * Intended architecture (see CLAUDE.md):
 * <ul>
 *   <li>3 domains (order, customer, product), each with 4 layers
 *       (service &gt; controller &gt; persistence, plus model).</li>
 *   <li>Every layer may use Model; otherwise only the layer directly beneath it.</li>
 *   <li>order may use customer and product; customer and product may use no other domain.</li>
 *   <li>A domain exposes only its Service and Model layers to other domains.</li>
 *   <li>Cross-domain service calls must originate in the Controller layer.</li>
 * </ul>
 * ArchUnit has no notion of nested artifacts (domain containing layers), of interfaces/exposed
 * parts of an artifact, or of reusable architecture templates. The two-dimensional
 * domain x layer structure therefore has to be flattened into many independent rules, and
 * every one of them has to be kept consistent by hand. Compare with {@link FlatLayeredArchitectureTest}
 * for the alternative of one big layered architecture.
 */
@AnalyzeClasses(packages = ArchitectureTest.ROOT, importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    static final String ROOT = "com.example.demo";

    private static final String ORDER = ROOT + ".order";
    private static final String CUSTOMER = ROOT + ".customer";
    private static final String PRODUCT = ROOT + ".product";

    private static final String[] DOMAINS = {ORDER, CUSTOMER, PRODUCT};
    private static final String[] LAYERS = {"service", "controller", "persistence", "model"};

    // -----------------------------------------------------------------------------------------
    // 1. Layering inside each domain.
    //    The layer pattern cannot be declared once and applied to the three domains, so we fall back
    //    to a Java helper method. consideringOnlyDependenciesInLayers() is essential: without it,
    //    the legitimate order -> customer/product dependencies would be reported as violations.
    //    The flip side is that this rule is blind to everything outside the domain - all
    //    cross-domain constraints need separate rules (section 2).
    // -----------------------------------------------------------------------------------------

    private static LayeredArchitecture layersOf(String domain) {
        return layeredArchitecture()
                .consideringOnlyDependenciesInLayers()
                .layer("Service").definedBy(domain + ".service..")
                .layer("Controller").definedBy(domain + ".controller..")
                .layer("Persistence").definedBy(domain + ".persistence..")
                .layer("Model").definedBy(domain + ".model..")
                .whereLayer("Service").mayOnlyAccessLayers("Controller", "Model")
                .whereLayer("Controller").mayOnlyAccessLayers("Persistence", "Model")
                .whereLayer("Persistence").mayOnlyAccessLayers("Model")
                .whereLayer("Model").mayNotAccessAnyLayer()
                .as("Layers of " + domain + " are only accessed top-down (service > controller > persistence), "
                        + "model by all");
    }

    @ArchTest
    static final ArchRule order_layers = layersOf(ORDER);

    @ArchTest
    static final ArchRule customer_layers = layersOf(CUSTOMER);

    @ArchTest
    static final ArchRule product_layers = layersOf(PRODUCT);

    // -----------------------------------------------------------------------------------------
    // 2. Dependencies between domains.
    //    Every allowed / forbidden pair of domains has to be spelled out. With n domains this grows
    //    with n^2, and nothing warns you when you add a new domain and forget to add its rules.
    // -----------------------------------------------------------------------------------------

    @ArchTest
    static final ArchRule customer_does_not_depend_on_other_domains =
            noClasses().that().resideInAPackage(CUSTOMER + "..")
                    .should().dependOnClassesThat().resideInAnyPackage(ORDER + "..", PRODUCT + "..")
                    .as("customer must not depend on any other domain");

    @ArchTest
    static final ArchRule product_does_not_depend_on_other_domains =
            noClasses().that().resideInAPackage(PRODUCT + "..")
                    .should().dependOnClassesThat().resideInAnyPackage(ORDER + "..", CUSTOMER + "..")
                    .as("product must not depend on any other domain");

    // -----------------------------------------------------------------------------------------
    // 3. Visibility: only Service and Model of a domain are visible to other domains.
    //    ArchUnit cannot mark parts of a package tree as "exposed"; instead we have to forbid access
    //    to the hidden layers from every other domain. Note that this has to be phrased as
    //    "the hidden layers of X" - adding a fifth layer to a domain silently makes it visible.
    // -----------------------------------------------------------------------------------------

    @ArchTest
    static final ArchRule only_service_and_model_of_customer_are_visible =
            noClasses().that().resideOutsideOfPackage(CUSTOMER + "..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            CUSTOMER + ".controller..", CUSTOMER + ".persistence..")
                    .as("customer only exposes its service and model layers");

    @ArchTest
    static final ArchRule only_service_and_model_of_product_are_visible =
            noClasses().that().resideOutsideOfPackage(PRODUCT + "..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            PRODUCT + ".controller..", PRODUCT + ".persistence..")
                    .as("product only exposes its service and model layers");

    @ArchTest
    static final ArchRule only_service_and_model_of_order_are_visible =
            noClasses().that().resideOutsideOfPackage(ORDER + "..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            ORDER + ".controller..", ORDER + ".persistence..")
                    .as("order only exposes its service and model layers");

    // -----------------------------------------------------------------------------------------
    // 4. Cross-domain calls must go Controller -> Service of the target domain.
    //    The intra-domain rule (section 1) cannot express this because it ignores foreign classes,
    //    and the domain rules (section 2/3) know nothing about layers. So yet another rule is
    //    needed that combines both dimensions.
    // -----------------------------------------------------------------------------------------

    @ArchTest
    static final ArchRule foreign_services_are_only_used_by_controllers =
            noClasses().that().resideInAnyPackage(
                            ORDER + ".service..", ORDER + ".persistence..", ORDER + ".model..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            CUSTOMER + ".service..", PRODUCT + ".service..")
                    .as("order uses the customer/product services only from its controller layer");

    // -----------------------------------------------------------------------------------------
    // 5. Completeness: every class must belong to a domain layer.
    //    Package patterns that match nothing do not fail - a typo or a new package (e.g.
    //    order.util) would simply be ignored by all rules above. So we need a rule that guards the
    //    rules.
    // -----------------------------------------------------------------------------------------

    @ArchTest
    static final ArchRule every_class_belongs_to_a_domain_layer =
            classes().that().resideInAPackage(ROOT + "..")
                    .and().doNotHaveSimpleName("OrderDemoApplication")
                    .should().resideInAnyPackage(Stream.of(DOMAINS)
                            .flatMap(d -> Stream.of(LAYERS).map(l -> d + "." + l + ".."))
                            .toArray(String[]::new))
                    .as("every class belongs to one of the 12 domain layers");
}
