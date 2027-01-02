---
id: "UP-0044"
product: "axon"
product-version: "5.4.4"
status: "reported"
workaround: false
upstream: ["https://github.com/AxonIQ/AxonFramework/issues/5461", "https://github.com/AxonIQ/AxonFramework/issues/5462"]
reported: "2027-01-01"
updated: "2027-01-02"
---

# UP-0044: Axon starts its initialization in a Spring application while Spring is creating a bean that Axon needs

## Symptom

An application on Spring Boot declares an `Executor` bean of its own and runs without a web server, as a plain
`@SpringBootTest` also does. Then one of two things happens with Axon Framework 5.4.4:

- **The application does not start.** With JPA, Spring reports a cycle of `entityManagerFactory`,
  `dataSourceScriptDatabaseInitializer` and `aggregateBasedJpaEventStorageEngine` (AxonIQ/AxonFramework#5461). Axon
  5.3.3 starts, but silently uses the in-memory event store.
- **A decorator is lost without a word.** A `DecoratorDefinition` bean that the main application class declares is never
  applied (AxonIQ/AxonFramework#5462). A `Module` bean there is lost too, and a `ConfigurationEnhancer` bean there stops
  the start.

This repository is not affected. The command service has no `Executor` bean and no JPA, and its enhancers are declared
in a configuration class of their own. Its `ConflictRetryExecutor` is a component of Axon and no Spring bean. A service
that later combines Axon with JPA meets the defect as soon as it declares an `Executor` bean.

The lost decorator was seen on 2026-12-28 in a review of AxonIQ/AxonFramework#5338 (UP-0001), and the failing start
while it was reproduced.

## Minimal reproduction

The two published issues (section Upstream issue draft) each hold one class that shows the defect. They ran on JDK 21
with Spring Boot 3.5.16 and 4.2.0 and with Axon Framework 5.4.4 and 5.5.0-RC1. #5461 names the further versions of its
example.

## Root cause

`SpringComponentRegistry` initializes Axon from `postProcessBeforeInstantiation`, right before Spring instantiates a
bean ([line 328][start]). `isSafeToInitialize` is meant to pick a moment at which no bean is in creation. It skips the
current bean ([line 343][check]), though Spring already treats that bean as being in creation too. When Axon then needs
exactly this bean, it goes wrong:

- In #5462 the bean is `demoApplication`. Axon asks for all decorators with `getBeansOfType` ([line 586][scan]), and
  Spring leaves out one whose declaring bean is in creation. It says so only at the TRACE level: "Ignoring match to
  currently created bean".
- In #5461 the bean is `dataSourceScriptDatabaseInitializer`. Axon sets up its JPA engine, which needs
  `entityManagerFactory`, and that one needs the initializer again.

The executor and the web server only decide which bean comes first. Without an own executor it is Spring Boot's
`applicationTaskExecutor`, and with an embedded server the web server factory. Axon needs neither of them in the usual
application. AxonIQ/AxonFramework#4974 is the case in which it does need `applicationTaskExecutor`.

The start from `postProcessBeforeInstantiation` came with AxonIQ/AxonFramework#5085 in 5.4.0. The lost decorator is
older, because 5.3.3 loses it too.

Only the moment matters: calling `initialize()` of the unmodified 5.4.4 class once while no bean is in creation cures
both examples and #4974. So "too early" in the two issues was not quite right, and the comment on #5461 corrects it.

[start]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.4/extensions/spring/spring/src/main/java/org/axonframework/extension/spring/config/SpringComponentRegistry.java#L328
[check]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.4/extensions/spring/spring/src/main/java/org/axonframework/extension/spring/config/SpringComponentRegistry.java#L343
[scan]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.4/extensions/spring/spring/src/main/java/org/axonframework/extension/spring/config/SpringComponentRegistry.java#L586

### The proposed change

`SpringComponentRegistry` also implements `BeanFactoryInitializer<ListableBeanFactory>`, a callback that Spring has
since 6.2 for work right before it creates the regular singletons. The present start stays, because Spring Boot creates
the web server with its filters, and `applicationTaskExecutor`, before that callback, and these beans may need Axon.

```diff
-public class SpringComponentRegistry implements
+public class SpringComponentRegistry implements BeanFactoryInitializer<ListableBeanFactory>,
+    @Override
+    public void initialize(ListableBeanFactory beanFactory) {
+        initialize();
+    }
```

The diff is shortened to what changes. What ran with it:

- Both examples work on Spring Boot 3.5.16 and 4.2.0.
- On `main` at `f8211a24f0` the 294 and 194 unit tests and the 93 integration tests of `axon-spring` and
  `axon-spring-boot-autoconfigure` have no failure, and none of the existing ones had to change. Some are
  skipped.
- Of 147 pairs of runs with and without the change, one application got worse. Its main class declares a decorator for
  the `CommandBus` and also gets the `CommandGateway` itself, through its constructor or a field. That is a real cycle.
  With an own executor and no web server it starts today and loses the decorator, and with the change it fails. Without
  an own executor, or with a web server, it fails today too. A `static` `@Bean` method avoids the failure. With the
  gateway as a parameter of a `@Bean` method the application starts and has its decorator.
- Axon 5.4.4 does not start on Spring 6.1.15 and 6.1.21, with or without the change, so the callback raises no minimum
  version.

Two cases stay as they are: #4974 on Spring Boot 4.1.0, and a decorator that needs `applicationTaskExecutor` in an
application without a web server. AOT and native images, DevTools and `spring-modulith` at run time were not tried.

### The changes that were tried and not proposed

| Change                                                               | Why not                                                                                                                                                   |
| -------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------- |
| The check also counts the current bean                               | It cures nothing. Every callback of a `BeanPostProcessor` runs inside the creation of a bean, so the start only moves to `postProcessAfterInitialization` |
| Decorators are looked up by name, as enhancers are                   | The silent loss becomes a failure at the start                                                                                                            |
| `@Lazy` on the `EntityManagerFactory` of the JPA engine              | It cures #5461 and #4974, but not #5462                                                                                                                   |
| The registry publishes an early application event to itself          | It cures all three, but needs guards against asynchronous listeners and for unresolved placeholders, which look like tricks                               |
| The callback, and the web server beans depend on a bean of Axon      | `postProcessBeforeInstantiation` can go, but an `applicationTaskExecutor` or a `TaskDecorator` that needs the gateway fails without a web server          |
| A start from the creation of `messageSource`, or of a last processor | The first takes a name that Spring reserves, and the second leaves out `BeanPostProcessor` beans                                                          |

A later split of the start into describing the components and creating them would cure #5461 in Axon itself. It is a
redesign, and it would not remove the cycle of the main class.

### The pull request of another contributor

On 2027-01-02 `mvanhorn` opened [AxonIQ/AxonFramework#5464](https://github.com/AxonIQ/AxonFramework/pull/5464), which
closes #5462. It looks up each decorator and each module by name, the second row of the table above. The author decided
to comment there instead of opening a competing pull request. Its change, the callback and both together ran on Axon
5.4.4 with Spring Boot 3.5.16 and 4.2.0, in applications without a web server:

| Application                                        | 5.4.4          | #5464 alone    | The callback alone | Both              |
| -------------------------------------------------- | -------------- | -------------- | ------------------ | ----------------- |
| the example of #5462                               | decorator lost | does not start | decorator applied  | decorator applied |
| the same with a `Module` in place of the decorator | module lost    | does not start | module applied     | module applied    |
| a decorator that needs `applicationTaskExecutor`   | decorator lost | does not start | decorator lost     | does not start    |
| a decorator bean method that returns `null`        | starts         | does not start | starts             | does not start    |

So each change does what the other one cannot. On the branch of #5464 at `80edcc586e` with the callback added, the unit
tests of `axon-spring` and `axon-spring-boot-autoconfigure` have no failure. CodeRabbit reported the `null` case there.

On the same day `mvanhorn` added the callback in `92b56b1696`, named the author's comment as its source and made the
lookup skip a `null` bean. That commit, applied to Axon 5.4.4, ran with Spring Boot 3.5.16 and 4.2.0:

| Application                                                         | 5.4.4                 | #5464 at `92b56b1696`           |
| ------------------------------------------------------------------- | --------------------- | ------------------------------- |
| the example of #5462                                                | decorator lost        | decorator applied               |
| a decorator that needs `applicationTaskExecutor`                    | decorator lost        | does not start, names decorator |
| a decorator bean method that returns `null`                         | starts                | starts                          |
| the example of #5461                                                | fails, cycle of #5461 | starts with the JPA engine      |
| a plain `@SpringBootTest` of that application with a web server     | fails, cycle of #5461 | starts with the JPA engine      |
| events in a connected Axon Server 2026.2.0, JPA only for other data | fails, cycle of #5461 | starts and publishes an event   |

So the pull request cures every case that the two issues name, and a second comment there asks to close #5461 with it.

### What Spring lacks

A callback right after Spring has registered the bean post-processors, before it creates the web server, would let Axon
start from one place. The start from the creation of `messageSource` comes close to that moment. In 101 runs only the
application with the real cycle got worse on Spring Boot. Without Spring Boot, `${...}` placeholders are not resolved
yet at that moment. spring-projects/spring-framework#32836 introduced `BeanFactoryInitializer` for a similar need. The
author decided on 2027-01-01 to propose nothing to Spring directly and to suggest it to the maintainers of Axon instead.

## Workaround

None is needed here (section Symptom), and no file carries a marker for this record. For an application that is
affected:

- `spring.task.execution.mode=force` makes Spring Boot create its own executor as well, which cures #5461.
- A decorator goes into a `@Configuration` class of its own, or its `@Bean` method becomes `static`. Spring [describes
  `static`](https://docs.spring.io/spring-framework/reference/core/beans/classpath-scanning.html) as a way to call such
  a method "without creating their containing configuration class as an instance", and recommends it for its own
  post-processors. It does not help a decorator that needs `applicationTaskExecutor`.

## Removal criteria

Not applicable while there is no workaround. The record moves to `fixed-upstream` when an Axon Framework release starts
the example of #5461 and applies the decorator of #5462.

## How to verify removal

Run the classes of the two issues on that release. The first application starts with the JPA engine, and the second one
prints "Decorating the CommandBus".

## Prior reports

Before the issues were published on 2027-01-01, the issues and pull requests of `AxonIQ/AxonFramework` were searched in
three rounds, with these queries:

- **For the decorator:** `DecoratorDefinition bean`, `DecoratorDefinition Spring`, `getBeansOfType decorator`,
  `SpringComponentRegistry decorator`, `decorator bean ignored`, `decorator not applied Spring`,
  `DecoratorDefinition not applied`, `decorator silently`, `SpringBootApplication DecoratorDefinition` and
  `DecoratorDefinition ignored`.
- **For the start:** `BeanCurrentlyInCreationException SpringComponentRegistry`,
  `SpringComponentRegistry "main application class"`, `SpringComponentRegistry initialization`, `Executor bean cycle`,
  `aggregateBasedJpaEventStorageEngine`, `applicationTaskExecutor` and `entityManagerFactory cycle`.

The discussions were searched for `DecoratorDefinition`, and the Axoniq forum for the same word and for
`decorator spring bean`. No hit was recognised as a report of either symptom. AxonIQ/AxonFramework#4974 is a similar
cycle, which Spring Boot 4.1.1 fixed.

Two open issues were among the hits, for example of `SpringComponentRegistry initialization` and
`entityManagerFactory cycle`. Their titles do not show what they have to do with the symptoms, and nobody opened them
before the publication. They were read later on the same day:

- [AxonIQ/AxonFramework#4575](https://github.com/AxonIQ/AxonFramework/issues/4575) is about `@MockitoBean`, but in [a
  comment of 2026-05-18](https://github.com/AxonIQ/AxonFramework/issues/4575#issuecomment-4475809063) `sdkawata` reports
  the start failure of #5461 on Axon 5.1.0: an own `taskExecutor` and a cycle around `entityManagerFactory`. So #5461
  partly duplicates that comment, and a second comment on #5461 says so since 2027-01-02. #5462, the lost decorator, was
  not reported there. `smcvb` calls the real fix "a rather tremendous undertaking" and changing the order in
  `SpringComponentRegistry` "a request for other bugs to come in".
- [AxonIQ/AxonFramework#3771](https://github.com/AxonIQ/AxonFramework/issues/3771), in the milestone 5.8.0, plans to
  rework the start and names `postProcessAfterInitialization` as the first questionable place.

The example that `sdkawata` links fails on 5.1.0 and 5.3.3 and starts on 5.4.0 and 5.4.4, because there it goes wrong
only with the JPA engine that Axon sets up itself. It ran on 5.4.4 in three more forms:

| The example                                                               | 5.4.4                 | With the proposed change |
| ------------------------------------------------------------------------- | --------------------- | ------------------------ |
| without its own Axon beans, so with the default JPA engine                | fails, cycle of #5461 | starts                   |
| the same with a `taskExecutor` bean instead of the excluded configuration | fails, cycle of #5461 | starts                   |
| with its own Axon beans and a `taskExecutor` bean                         | starts                | not run                  |

AxonIQ/AxonFramework#4340 and #4364 are about other cycles of Spring Boot and Axon beans, which 5.1.0 fixed.

No trace was found in the history, the branches, the issues or the pull requests of Axon that a `BeanFactoryInitializer`
was tried. Right before the comments were published on 2027-01-02, the queries `SpringComponentRegistry`,
`BeanFactoryInitializer`, `isSafeToInitialize` and `postProcessBeforeInstantiation` ran again over the issues and pull
requests of `AxonIQ/AxonFramework`, and `BeanFactoryInitializer` over those of `spring-projects/spring-framework`. They
found nothing new.

## Upstream issue draft

Both issues were published on 2027-01-01 after the author's approval, and the comments on the cause on 2027-01-02. The
texts below were read back from GitHub.

### AxonIQ/AxonFramework#5461

Title: Application with JPA and its own `Executor` bean fails to start

<!-- prettier-ignore -->
````markdown
An application that uses Axon together with Spring Data JPA stops starting as soon as it declares an `Executor` bean of its own, for example an `ExecutorService` for reports. Spring reports a cycle between beans that the application did not declare, and the executor is not mentioned.

This happens when no web server starts. That includes a plain `@SpringBootTest` of a web application: the application itself starts, but its test doesn't. It also happens when the events are stored in Axon Server (`axoniq-spring-boot-starter`) and JPA is used only for other data.

### Basic information

* Axon Framework version: 5.4.0, 5.4.4 and 5.5.0-RC1
* JDK version: 21
* Complete executable reproducer if available: the class below, with `axon-spring-boot-starter`, `spring-boot-starter-data-jpa` and `h2`

With Axon 5.4.4 it fails on Spring Boot 3.5.16, 4.0.8, 4.1.2 and 4.2.0. #4974 reported a similar cycle, which was fixed in Spring Boot 4.1.1.

### Steps to reproduce

Start this application:

```java
package demo;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

    @Bean(destroyMethod = "shutdown")
    public ExecutorService reportExecutor() {
        return Executors.newFixedThreadPool(4);
    }
}
```

### Expected behaviour

The application starts, as it does without the `reportExecutor` bean or without Axon.

### Actual behaviour

This is the main part of the output with Spring Boot 4.2.0:

```
APPLICATION FAILED TO START

The dependencies of some of the beans in the application context form a cycle:

┌─────┐
|  entityManagerFactory defined in class path resource [org/springframework/boot/hibernate/autoconfigure/HibernateJpaConfiguration.class]
↑     ↓
|  dataSourceScriptDatabaseInitializer defined in class path resource [org/springframework/boot/jdbc/autoconfigure/DataSourceInitializationAutoConfiguration.class]
↑     ↓
|  aggregateBasedJpaEventStorageEngine defined in class path resource [org/axonframework/extension/springboot/autoconfig/JpaEventStoreAutoConfiguration.class]
└─────┘
```

The message ends with the advice to set `spring.main.allow-circular-references=true`, but that doesn't help.

With Axon 5.3.3 the same application starts, but it silently uses the in-memory event store. Without the `reportExecutor` bean it uses the JPA one.

As a workaround, set `spring.task.execution.mode=force`. Spring Boot then creates its own executor next to the one of the application, and the application starts.

### Possible cause

I think Axon starts its initialization too early here. `SpringComponentRegistry` does it when Spring creates the first bean. Usually that is `applicationTaskExecutor`, and everything works.

With an `Executor` bean of its own, the application doesn't get that one. The first bean is then `dataSourceScriptDatabaseInitializer`, and Axon asks for its `aggregateBasedJpaEventStorageEngine` bean before the database is ready.

#4974 may have the same cause.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

### AxonIQ/AxonFramework#5462

Title: `DecoratorDefinition` bean in the main application class can be silently ignored

<!-- prettier-ignore -->
````markdown
I found this while working on #5338. An earlier version of it asked users to declare a decorator as a Spring bean.

I declared one as [the reference guide](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.4/docs/reference-guide/modules/configuration/pages/spring.adoc?plain=1#L62-L63) describes, and it was never applied. The application started and worked, and nothing in the log said that the decorator was missing.

I see it when all of these come together:

- The decorator is declared in the main application class.
- The application has an `Executor` bean of its own, for example an `ExecutorService`.
- No web server starts. This includes a plain `@SpringBootTest` of a web application, so the decorator can be applied in the running application and be missing in its test.

### Basic information

* Axon Framework version: 5.4.4 and 5.5.0-RC1
* JDK version: 21
* Complete executable reproducer if available: the class below, with `axon-spring-boot-starter` and `spring-boot-starter` (Spring Boot 3.5.16 or 4.2.0)

### Steps to reproduce

Start this application:

```java
package demo;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.axonframework.common.configuration.DecoratorDefinition;
import org.axonframework.messaging.commandhandling.CommandBus;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args).getBean(CommandBus.class);
    }

    @Bean
    public DecoratorDefinition<CommandBus, CommandBus> myCommandBusDecorator() {
        return DecoratorDefinition.forType(CommandBus.class)
                                  .with((config, name, delegate) -> {
                                      System.out.println("Decorating the CommandBus");
                                      return delegate;
                                  });
    }

    @Bean(destroyMethod = "shutdown")
    public ExecutorService reportExecutor() {
        return Executors.newFixedThreadPool(4);
    }
}
```

### Expected behaviour

The application prints "Decorating the CommandBus". If Axon cannot use the decorator, the application should fail to start.

### Actual behaviour

The application starts, but doesn't print the line. Without the `reportExecutor` bean it does.

Other beans in the main class are affected too. I tried each of them in place of the decorator:

- A `Module` bean is also silently ignored.
- A `ConfigurationEnhancer` bean makes the start fail: Spring reports a cycle with `demoApplication`.

I found two workarounds: move the decorator to a separate `@Configuration` class, or make its `@Bean` method `static`.

### Possible cause

Probably the same as in #5461: Axon starts its initialization too early. With the `reportExecutor` bean, Spring is still creating `DemoApplication` at that moment, so Axon doesn't find the decorator declared in it.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

### Comment on AxonIQ/AxonFramework#5461 (2027-01-02)

Published as [comment 8286931210](https://github.com/AxonIQ/AxonFramework/issues/5461#issuecomment-8286931210):

<!-- prettier-ignore -->
````markdown
I did some more debugging on this example and the one from #5462. I think both have the same cause, and a small change fixes both when I try it locally.

Since #5085, Axon starts its initialization right before Spring instantiates a bean, and `isSafeToInitialize` checks that no other bean is in creation. But Spring already treats the bean that it is about to instantiate as being in creation too, and the check ignores that bean. So "too early" in my description wasn't quite right. It goes wrong when Axon needs exactly that bean:

- In #5462 it is `DemoApplication`. Axon asks for all decorators, and Spring silently leaves out the one that is declared there.
- Here it is `dataSourceScriptDatabaseInitializer`. Axon sets up its JPA event storage engine, which needs `entityManagerFactory`, and that one needs `dataSourceScriptDatabaseInitializer` again.

Spring has a callback for work that has to happen right before it creates the regular singletons, `BeanFactoryInitializer`. In both examples no bean is in creation then, so I let `SpringComponentRegistry` implement `BeanFactoryInitializer<ListableBeanFactory>` too:

```java
@Override
public void initialize(ListableBeanFactory beanFactory) {
    initialize();
}
```

The callback exists since Spring 6.2, but Axon 5.4.4 doesn't start on Spring 6.1 for me even without the change. The existing tests of `axon-spring` and `axon-spring-boot-autoconfigure` pass with this change.

I also compared many small applications with and without the change: with and without a web server, with JPA, with their own executors and decorators, and without Spring Boot. Only one of them got worse, and it is an unusual one. Its main class declares a decorator for the `CommandBus` and also gets the `CommandGateway` itself, through its constructor or a field. That is a real cycle, and [the Spring documentation](https://docs.spring.io/spring-framework/reference/core/beans/java/composing-configuration-classes.html) advises against such injection into configuration classes. Today it starts only if it has an `Executor` bean of its own and no web server, and then it silently ignores the decorator. With the change it fails to start in that case too, which I think is the better outcome.

I kept `postProcessBeforeInstantiation`, because Spring creates some beans even before this callback, such as the embedded web server with its filters and the `applicationTaskExecutor`, and they may need Axon components. If Axon itself needs such a bean, the problem remains, as in #4974 on Spring Boot 4.1.0.

In the long run, a similar callback in Spring that comes before all these beans would be cleaner. Axon could then start only there, and `postProcessBeforeInstantiation` could go. `BeanFactoryInitializer` itself was added for a similar need (spring-projects/spring-framework#32836). Would it make sense for you to suggest such a callback to the Spring team?

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

### Comment on AxonIQ/AxonFramework#5462 (2027-01-02)

Published as [comment 8286931752](https://github.com/AxonIQ/AxonFramework/issues/5462#issuecomment-8286931752):

<!-- prettier-ignore -->
````markdown
I did some more debugging on this one together with #5461. Axon starts its initialization while Spring is creating `DemoApplication`, so Spring leaves out the decorator that is declared there. #5461 has the same cause, and a small change fixes both when I try it locally. The details are in [my comment there](https://github.com/AxonIQ/AxonFramework/issues/5461#issuecomment-8286931210).

I also found a similar case that this change doesn't fix, and it doesn't need an `Executor` bean of its own. Without a web server, a decorator that gets Spring Boot's `applicationTaskExecutor` injected is ignored too. The change starts Axon from Spring's `BeanFactoryInitializer` callback, but Spring creates that executor even earlier. Axon then still starts at that moment, so Spring can't create the decorator yet. Making its `@Bean` method `static` doesn't help here.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

### Second comment on AxonIQ/AxonFramework#5461 (2027-01-02)

Published as [comment 8287342836](https://github.com/AxonIQ/AxonFramework/issues/5461#issuecomment-8287342836):

<!-- prettier-ignore -->
````markdown
I should have linked #4575 here. In [a comment there](https://github.com/AxonIQ/AxonFramework/issues/4575#issuecomment-4475809063), sdkawata describes nearly the same problem on Axon 5.1.0: an application with a `taskExecutor` of its own doesn't start, because Spring reports a cycle around `entityManagerFactory`.

The example linked there declares its own Axon beans for JPA, and it starts for me on Axon 5.4.4. When I remove these beans, Axon uses its default JPA event storage engine, and I get exactly the cycle from this issue. With the change above, the example starts again.

So I think that comment and this issue are about the same problem. `@MockitoBean`, the topic of #4575 itself, is a different case, and I don't think the change helps there.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

### Comment on AxonIQ/AxonFramework#5464 (2027-01-02)

Published as [comment 8298771041](https://github.com/AxonIQ/AxonFramework/pull/5464#issuecomment-8298771041):

<!-- prettier-ignore -->
````markdown
Thanks for picking this up! An application that fails to start is much better than a decorator that is silently lost.

I applied your change to Axon 5.4.4 and ran the example from #5462 with Spring Boot 3.5.16 and 4.2.0. The application no longer starts, and Spring reports a cycle that consists of `demoApplication` alone. So the loss is no longer silent, but in this example the decorator still can't be declared in the main class, and the message doesn't mention the decorator.

That is because Axon looks for the decorator while Spring is still creating `DemoApplication`. In [a comment on #5461](https://github.com/AxonIQ/AxonFramework/issues/5461#issuecomment-8286931210) I described a small change that also lets Axon start right before Spring creates the regular singletons, when `DemoApplication` isn't in creation yet. When I add it to yours, the example starts and the decorator is applied. A `Module` bean in its place works too.

My change alone isn't enough either. In another application, without a web server, the decorator gets Spring Boot's `applicationTaskExecutor` injected. With my change alone, this decorator is still silently lost. With yours added, the application fails to start, and the message names the decorator.

So I think the two belong together. What do you think about adding mine to this PR?

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

### Second comment on AxonIQ/AxonFramework#5464 (2027-01-02)

Published as [comment 8304262474](https://github.com/AxonIQ/AxonFramework/pull/5464#issuecomment-8304262474):

<!-- prettier-ignore -->
````markdown
Thanks for adding it, and for the credit!

I applied 92b56b16 to Axon 5.4.4 and ran both examples with Spring Boot 3.5.16 and 4.2.0. The decorator from #5462 is applied now, and the example from #5461 starts too, with its JPA event store.

So this PR could close #5461 as well. Could you add that to the description, together with the second change: that Axon can now start right before Spring creates the regular singletons?

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

### Reviews of the comments

A fact pass of a fresh Claude agent on Opus and of Codex and a cold reader pass of both read the successive versions.
The last four corrections were not reviewed again, which the author agreed to on 2027-01-02. Fixed:

- The first versions described two causes. It is one: Axon needs the bean that is being created.
- "Today this application starts" left out that it needs an own executor and no web server for that.
- "Axon could always start from there" promised more of a new callback in Spring than the trials show.
- The text did not say what stays broken, above all #4974.
- The readers did not see whether Axon fails on Spring 6.1 without the change, or what "the new callback" in #5462 is.

Declined:

- To say that counting the current bean in the check does not help: a detail that the maintainers do not need.
- To mention the fallback in `postProcessAfterInitialization` and an own `bootstrapExecutor`: neither changes the cause
  or the proposal.
- To remove the sentence on "too early": it corrects the published issue.

The second comment on #5461 had the same passes. All of them stumbled over one sentence, which named one change of the
example where the run had two. A new run with the one change gave the same cycle, and the text now describes that run.
The invitation to merge the issues went, because the maintainers decide that. The author agreed to publish the corrected
text without another review.

The comment on #5464 had the same passes twice, before and after the corrections. They asked what the better moment for
the start is, whether a `Module` behaves the same and that the second case is another application, and the text says so
now. Declined in the last round:

- To leave out that the decorator still cannot be declared in the main class, because a `static` `@Bean` method works:
  the sentence is about the example as it stands, and #5462 names that workaround.
- To ask whether the callback should rather be discussed in a follow-up: the question leaves the answer open already.

The second comment on #5464 had the same passes once. Fixed: the draft asked for "the earlier start", although #5461
calls the start too early, and it now names the moment. Declined: to leave out that the pull request could close #5461,
because the two cases that Codex missed ran afterwards. The author agreed to publish the corrected text without another
review.
