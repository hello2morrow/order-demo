package com.example.demo.architecture;

import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * The order-demo architecture expressed with ArchUnit, approach 2:
 * "one flat layered architecture with 12 layers".
 * <p>
 * Each domain x layer combination becomes its own layer and every allowed edge of the dependency
 * graph is listed explicitly. This is a single rule, but:
 * <ul>
 *   <li>the layer pattern (service &gt; controller &gt; persistence, model) is repeated per domain;</li>
 *   <li>domain-level intent ("order may use customer and product", "only service and model are
 *       exposed", "cross-domain calls start in the controller") is not written down anywhere - it
 *       is only implicitly encoded in the 12 access lists below;</li>
 *   <li>adding a domain means adding 4 layers and touching the access lists of every domain
 *       that may use it; adding a layer means touching every domain.</li>
 * </ul>
 */
@AnalyzeClasses(packages = ArchitectureTest.ROOT, importOptions = ImportOption.DoNotIncludeTests.class)
class FlatLayeredArchitectureTest {

    private static final String O = ArchitectureTest.ROOT + ".order";
    private static final String C = ArchitectureTest.ROOT + ".customer";
    private static final String P = ArchitectureTest.ROOT + ".product";

    @ArchTest
    static final ArchRule domains_and_layers = layeredArchitecture()
            .consideringOnlyDependenciesInLayers()

            .layer("Order.Service").definedBy(O + ".service..")
            .layer("Order.Controller").definedBy(O + ".controller..")
            .layer("Order.Persistence").definedBy(O + ".persistence..")
            .layer("Order.Model").definedBy(O + ".model..")

            .layer("Customer.Service").definedBy(C + ".service..")
            .layer("Customer.Controller").definedBy(C + ".controller..")
            .layer("Customer.Persistence").definedBy(C + ".persistence..")
            .layer("Customer.Model").definedBy(C + ".model..")

            .layer("Product.Service").definedBy(P + ".service..")
            .layer("Product.Controller").definedBy(P + ".controller..")
            .layer("Product.Persistence").definedBy(P + ".persistence..")
            .layer("Product.Model").definedBy(P + ".model..")

            // order: own layers top-down, plus the *Service* (from Controller only) and *Model*
            // layers of customer and product
            .whereLayer("Order.Service").mayOnlyAccessLayers(
                    "Order.Controller", "Order.Model", "Customer.Model", "Product.Model")
            .whereLayer("Order.Controller").mayOnlyAccessLayers(
                    "Order.Persistence", "Order.Model",
                    "Customer.Service", "Customer.Model",
                    "Product.Service", "Product.Model")
            .whereLayer("Order.Persistence").mayOnlyAccessLayers(
                    "Order.Model", "Customer.Model", "Product.Model")
            .whereLayer("Order.Model").mayOnlyAccessLayers("Customer.Model", "Product.Model")

            // customer: own layers only
            .whereLayer("Customer.Service").mayOnlyAccessLayers("Customer.Controller", "Customer.Model")
            .whereLayer("Customer.Controller").mayOnlyAccessLayers("Customer.Persistence", "Customer.Model")
            .whereLayer("Customer.Persistence").mayOnlyAccessLayers("Customer.Model")
            .whereLayer("Customer.Model").mayNotAccessAnyLayer()

            // product: own layers only
            .whereLayer("Product.Service").mayOnlyAccessLayers("Product.Controller", "Product.Model")
            .whereLayer("Product.Controller").mayOnlyAccessLayers("Product.Persistence", "Product.Model")
            .whereLayer("Product.Persistence").mayOnlyAccessLayers("Product.Model")
            .whereLayer("Product.Model").mayNotAccessAnyLayer();
}
