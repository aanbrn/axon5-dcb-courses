// SPDX-License-Identifier: MIT
plugins { id("courses.test-suites") }

dependencies {
    api(project(":contracts-kernel"))
    // The annotations (@Command, @TargetEntityId, @JsonTypeInfo) are metadata only: the contracts carry no Axon or
    // Jackson runtime (D-04, D-44). `@TargetEntityId` lives in `org.axonframework.modelling.annotation`, an allowed
    // contracts package. The commands do not depend on the events module (D-02).
    compileOnly(libs.axon.messaging)
    compileOnly(libs.axon.modelling)
    compileOnly(libs.jackson.annotations)
}
