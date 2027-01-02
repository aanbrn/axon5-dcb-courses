---
status: diagnosed
trigger: "Axon Framework 5.4.4 starts the initialization of SpringComponentRegistry too early: an application with JPA and its own Executor bean fails to start (AxonIQ/AxonFramework#5461), and a DecoratorDefinition bean in the main application class is silently ignored (AxonIQ/AxonFramework#5462)"
created: 2027-01-01T12:50:00Z
updated: 2027-01-01T17:40:00Z
---

## Current Focus

hypothesis: "Confirmed. The second trial is finished: a start from BeanFactoryInitializer, and for servlet applications from a depends-on of the web server beans (variant bfiD), cures #5461, #5462 and #4974 and removes postProcessBeforeInstantiation."
test: "Done: 139 application rows, 12 rows with WebFlux, the unit and integration tests of the two Spring modules"
expecting: "-"
next_action: "None. UP-0044 records what went to the maintainers."
bug_class: Bohrbug
reasoning_checkpoint: null
tdd_checkpoint: null

## Session Loop

goal: find_root_cause_only
tdd_mode: false
tdd_phase: none
resume_count: 1
awaiting: none
question: none
last_next_action: null

## Symptoms

expected: "The application with JPA starts. The application with the decorator prints 'Decorating the CommandBus'."
actual: "The application with JPA does not start. The application with the decorator starts without printing the line."
errors: "JPA: 'The dependencies of some of the beans in the application context form a cycle' with entityManagerFactory, dataSourceScriptDatabaseInitializer and aggregateBasedJpaEventStorageEngine. Decorator: none."
reproduction: "The classes in both issues: no web server, and the application has an Executor bean of its own (reportExecutor). Without that bean, with spring.task.execution.mode=force or with a web server both work."
started: "JPA: fails on 5.4.0, 5.4.4 and 5.5.0-RC1. 5.3.3 starts, but silently uses the in-memory event store. Decorator: 5.4.4 and 5.5.0-RC1."

## Scope and limits

The defect is in Axon Framework, not in this repository. This session only diagnoses, so no fix goes anywhere:

- Nothing is published, pushed or commented. GitHub is read-only, with `env -u GH_TOKEN gh …`.
- No file of this repository changes except this session file. No commit.
- The clone `~/.cache/af-5326/wt` belongs to an open pull request. Read it with `git show` and
  `git grep` only. Source of the release: `axon-5.4.4`, newest state: `upstream/main`.
- Work in a new directory under `scratchpad/deco/debug/`, with absolute paths,
  because the working directory of the session moves. Leave the other directories there as they are.
- `.env` and other ignored files that can hold secrets stay closed.
- Do not stop a process that you did not start, and do not load the machine with more than about four JVMs at once.

## Questions to answer

1. Do both failures disappear when only the moment of the initialization changes? Try at least these moments and say for
   each what it cures and what it breaks: before the first singleton (an event or a hook that Spring calls before
   `preInstantiateSingletons`), and the present moment with the current bean included in the check.
2. Does a later or earlier moment bring back what AxonIQ/AxonFramework#5085 (commit `869289343a`) cured? Its test is
   `SpringComponentRegistryBindHandlerAdvisorTest`.
3. Is the lookup with `getBeansOfType` a second, independent cause of the silent loss in #5462?
4. Does AxonIQ/AxonFramework#4974 (Spring Boot 4.1.0, `applicationTaskExecutor`) go away with the same change? #5461
   says that it may have the same cause.
5. Does any sentence of the section Possible cause in #5461 or #5462 turn out to be wrong?

An answer counts when a run shows it. Keep apart what ran and what was only read.

## Answers

Variants: hook = unmodified 5.4.4 class, initialize() called right after registerBeanPostProcessors; evt = early
application event; bfi = BeanFactoryInitializer; N = without the fallback in postProcessAfterInitialization; self =
current bean included in the check; late = after all singletons. All of this ran; see Evidence for the logs.

1. Yes. hook, evt and bfi cure both reproducers with only the moment changed. hook breaks only an application whose main
   class itself needs an Axon component (a real cycle, hidden today). evt and bfi come after the web server, and bfi also
   after bootstrapExecutor, so they work there only through the fallback (or break early beans without it). self cures
   nothing: it hands over to the fallback and also loses an enhancer of the main class.
2. An earlier moment does not. self does (the test fails as on 5.3.3). evt and bfi pass the test but bring the failure
   back in a web application on Boot 4.2.0. The test also passes on the direct parent of #5085, so it does not tell
   #5085 from its parent.
3. No. It is the reason that the loss is silent, and only while a bean is in creation.
4. Yes: hook, evt and bfiN start the application of #4974 on Boot 4.1.0. bfi does not.
5. #5461: "too early" is imprecise, not false. What matters is that a bean is in creation at that moment: an earlier call
   (hook) and a later one (late, after all singletons) both cure the two reproducers, although late breaks every bean
   with an injected Axon component. "Usually that is applicationTaskExecutor, and
   everything works" holds only without a web server on Boot 3.5 and later, except 4.1.0. "the first bean" and "before
   the database is ready" are simplifications. "#4974 may have the same cause" is confirmed. #5462: "too early" as
   above; the rest is right.

## Follow-up trial

The cause is accepted. This step looks for a change inside Axon itself that cures both issues, as a local trial. Its
result feeds a comment for the maintainers; nothing is published or offered from here, and "Scope and limits" stays in
force. The trial lives in `scratchpad/deco/debug/fix`, and a build of Axon takes `git archive upstream/main`, never a
worktree of the clone.

Goal: the smallest change to the Spring extension (SpringComponentRegistry or its auto-configuration) with which the
initialization starts while no bean that matters is in creation. The hook of the first trial proves the cause, but it is
no callback that a library can use.

1. Which mechanisms do Spring, Spring Boot, other libraries and Axon itself already use to start work at that point?
2. Candidates, each dropped as soon as a run refutes it, and any better one found:
   a. A dedicated infrastructure bean that nothing else needs, created during registerBeanPostProcessors, whose creation
      starts the initialization. Which BeanPostProcessors are missing then, and what do the beans lose by it?
   b. An early application event or BeanFactoryInitializer, with a fix for the web server, bootstrapExecutor and the
      fallback.
   c. The present moment, with isSafeToInitialize seeing the current bean and a bean that waits through depends-on,
      and a fallback that is safe.
   d. The present moment, with the need removed: the JPA engine enhancer takes its EntityManagerFactory lazily. Which
      of the two issues does that cure?
3. Every survivor runs all applications of the first trial. Can any change make maininj work?
4. The best one runs the tests of the Spring modules on upstream/main, with and without the change.

### Outcome of the trial

Result: variant evtR, ported to upstream/main as `scratchpad/deco/debug/fix/axon/fix.diff`, one class
(SpringComponentRegistry). The present moment stays, because the web server is created before everything else. In
addition the registry publishes an application event to itself. Spring holds such an early event back until all
BeanPostProcessors are registered and delivers it before it creates the remaining singletons, and no bean is in creation
then. Two details belong to it, each with a run that fails without it: the listener refuses asynchronous execution, and
it registers Spring's default placeholder resolver when there is none yet.

| Candidate | #5461 | #5462 | #4974 | #5085 test | Breaks |
| --- | --- | --- | --- | --- | --- |
| a1, creation of a last BeanPostProcessor bean | cured | cured | cured | passes | unordered BeanPostProcessors missing, maininj |
| a2, a1 that registers the others first | cured | cured | cured | passes | placeholders without Boot, maininj |
| msg, bean named messageSource | cured | cured | cured | passes | placeholders without Boot, maininj, a reserved name |
| evtK, early event only | cured | cured | cured | passes | placeholders without Boot, maininj |
| evtR, evtK with the resolver | cured | cured | cured | passes | maininj |
| bfiK, BeanFactoryInitializer | cured | cured | remains | passes | maininj |
| c2, stricter check | remains | remains | remains | passes | nothing new |
| d, lazy EntityManagerFactory | cured | remains | cured | not run | nothing new |
| bl, bfiK with @Lazy on the EntityManagerFactory | cured | cured | cured | passes | maininj |

- Second choice: bl (`fix/axon/lazy.diff`), added by the session manager after the trial. It is bfiK and one annotation,
  @Lazy on the EntityManagerFactory parameter of JpaEventStoreAutoConfiguration. It has the same outcome as evtR in all
  101 shared application runs and in the 27 runs of the packaged jars, JPA with a deferred or asynchronous bootstrap
  included.
- What decides between them: without a web server and without an own executor, Spring Boot's applicationTaskExecutor is
  still in creation at the moment of bl. A decorator that needs this executor is lost silently today, and with bl too.
  evtR applies it (application deco-exec, `fix/logs/deco-exec.txt`).
- maininj cannot work with any moment: its main class needs the gateway, and the gateway needs the decorator of the main
  class. It fails today as well with mode=force and with a web server.
- Decision for the maintainers: an application like maininj starts today and loses its decorator silently. With either
  change it fails at startup, and the message does not name the cycle.
- Not tried: AOT and native images, DevTools, Spring Modulith at runtime, an Axon Server connection, and a WebFlux server.

### Second trial: without postProcessBeforeInstantiation

Everything is in `scratchpad/deco/debug/fix/boot2`. Two variants were compared, both on upstream/main f8211a24f0.

- bfiX (`axon/bfiX-main.diff`, 32 lines added, 2 removed): the present moment, BeanFactoryInitializer, and no start
  while Spring creates its bootstrap executor.
- bfiD (`axon/bfiD-main.diff`, 49 added, 75 removed): postProcessBeforeInstantiation, the start in
  postProcessAfterInitialization and both deferral checks are gone. Two documented points replace them.
  1. BeanFactoryInitializer starts Axon right before Spring creates the remaining singletons.
  2. In a servlet application, the WebServerFactory and ServletContextInitializer beans depend on a bean that starts
     Axon (AbstractDependsOnBeanFactoryPostProcessor of Spring Boot), because Spring Boot creates filters and servlets
     before point 1.

| Application | unmodified | bfiK | bfiX | bfiD | evtR |
| --- | --- | --- | --- | --- | --- |
| #5461, #5462 | fail, lost | cured | cured | cured | cured |
| #4974, JPA with deferred or asynchronous bootstrap | fail | fail | cured | cured | cured |
| decorator that needs applicationTaskExecutor | lost | lost | cured | cured | cured |
| servlet filter with the gateway, embedded and WAR | works | works | works | works | works |
| own conversionService that a decorator needs | fails | fails | fails | works | works |
| own conversionService or messageSource (conv, msgval) | fails | fails | fails | works | fails |
| executor or TaskDecorator that needs the gateway, no web server | works | works | fails | fails | works |
| user's decorator for the executor itself, no web server | works | works | lost | lost | works |
| decorator that needs a filter registration bean | works | not run | works | lost | works |
| maininj | lost | fails | fails | fails | fails |

- Tests of the two modules: bfiD 294, 198 and 93 (integration) run, 0 failed. Nine start calls in two existing tests
  were changed to initialize(beanFactory), because they start Axon through the removed callback, and one assertion,
  because the configuration error is no longer wrapped in another exception. bfiX 294, 196 and 93 run, 1 failed, the
  same assertion.
- Recommendation of the session manager: bfiD. It is smaller than the present code, and no bean of the application is in
  creation at either moment.
- Not run: AOT and native images, DevTools, a management server on its own port, an Axon Server connection.

### What went to the maintainers

On 2027-01-02 the comments on #5461 and #5462 proposed bfiK, the smallest change, and not bfiD. Every larger variant needs
exceptions of its own. UP-0044 (`docs/upstream/0044-spring-initialization-inside-bean-creation.md`) holds the result, the
limits and the published texts. The directories under `scratchpad` are deleted once that record is merged.

## Eliminated

- hypothesis: "Looking up decorators by name, as enhancers are looked up since #5085, cures #5462."
  evidence: "Tried in scratchpad/deco/fix: the silent loss only turns into a failure at startup."
  timestamp: 2027-01-01
- hypothesis: "Candidate a (a1): the creation of a last BeanPostProcessor bean is a clean moment."
  evidence: "It cures both issues, but the beans that the initialization creates miss every unordered BeanPostProcessor, Axon's own included (4.2.0-5.4.4-act/a1/beans.log:92)."
  timestamp: 2027-01-01
- hypothesis: "Candidate c (c2): the present moment is safe when a bean with waiting dependents does not count as safe."
  evidence: "#5461, #5462 and #4974 all remain (debug/fix/logs/matrix-c2.txt). Every BeanPostProcessor callback runs inside the creation of a bean."
  timestamp: 2027-01-01
- hypothesis: "Candidate d: with the EntityManagerFactory taken lazily, the moment does not matter."
  evidence: "It cures #5461 and #4974, but not #5462: the decorator and the Module of the main class are still lost, and the application with the enhancer still does not start (debug/fix/logs/matrix-d.txt)."
  timestamp: 2027-01-01
- hypothesis: "Candidate b with BeanFactoryInitializer (bfiK) cures everything that the early event cures."
  evidence: "JPA with deferred or asynchronous bootstrap still fails on Boot 4.2.0 (debug/fix/logs/boot-bfiK.txt). It remains the second choice, as the smaller and later change."
  timestamp: 2027-01-01

## Evidence

- timestamp: 2027-01-01
  checked: "A copy of SpringComponentRegistry of 5.4.4 that prints the bean that starts the initialization (scratchpad/deco/trig: src, out and one log for each variant), on Spring Boot 3.5.16 and 4.2.0"
  found: "applicationTaskExecutor without an own executor and with mode=force; tomcatServletWebServerFactory with a web server; demoApplication in the decorator example; dataSourceScriptDatabaseInitializer in the JPA example. Every one of them was itself in creation at that moment."
  implication: "The own executor and the missing web server only decide which bean comes first."
- timestamp: 2027-01-01
  checked: "TRACE log of Spring on Boot 4.2.0, decorator example (scratchpad/deco/review2/tout)"
  found: "Right after the trigger: 'Ignoring match to currently created bean demoApplication'."
  implication: "getBeansOfType leaves the decorator out because its declaring bean is in creation."
- timestamp: 2027-01-01
  checked: "Boot 4.1.0 with Axon 5.4.4 and no own executor (scratchpad/deco/review2)"
  found: "The initialization starts at applicationTaskExecutor, and the cycle leads through entityManagerFactoryBuilder back to it."
  implication: "#4974 can be the same defect."
- timestamp: 2027-01-01
  checked: "JPA example with spring.sql.init.mode=never"
  found: "The first bean is entityManagerFactory itself, and the start fails too."
  implication: "The database initializer is not special."

- timestamp: 2027-01-01
  checked: "READ: Spring Framework v6.2.19 and v7.1.0 (scratchpad/deco/debug/spring): AbstractApplicationContext.finishBeanFactoryInitialization, AbstractBeanFactory.doGetBean, DefaultListableBeanFactory.getBeansOfType"
  found: "(a) Order: registerBeanPostProcessors, initMessageSource, initApplicationEventMulticaster, onRefresh (web server), registerListeners (early events), bean bootstrapExecutor, conversionService, BeanFactoryInitializer beans, LoadTimeWeaverAware beans (the JPA factory bean), preInstantiateSingletons. (b) doGetBean creates the depends-on beans (v7.1.0 line 322) before it marks the bean itself as in creation (line 344). (c) getBeansOfType skips a bean only when the bean named in the exception is still in creation."
  implication: "(a) BeanFactoryInitializer is not before the first singleton when Boot supplies bootstrapExecutor. (b) 'Nothing else is in creation' does not mean 'no other bean waits for this one'. (c) With no bean in creation getBeansOfType cannot skip silently. All three need a run."
- timestamp: 2027-01-01
  checked: "RUN by earlier work, read now: logs of scratchpad/deco/review2/out"
  found: "Axon 5.3.3 on Boot 4.2.0 also loses the decorator silently (4.2.0-5.3.3-plain/deco/run.log), and on Boot 3.4.12 the JPA application fails even without an own executor (3.4.12-5.4.4-jpa/jpa-noexec/run.log)."
  implication: "The silent loss is older than #5085. What saves the usual application is the executor that Boot 3.5+ creates first, not anything in Axon."

- timestamp: 2027-01-01
  checked: "RUN: 12 variants x 23 application runs on Boot 3.5.16, 4.1.0 and 4.2.0 (debug/matrix1-clean.txt, logs in debug/logs/<classpath>/<variant>/<app>.log, sources and diffs in debug/variants). Controls: the unmodified 5.4.4 jar, a copy that only prints, and the jar with a hook that only prints. All three gave the same outcomes as the issues."
  found: "jar+hook is the UNMODIFIED 5.4.4 class, with initialize() called once right after registerBeanPostProcessors, where no bean is in creation. It cures the JPA start, the decorator, the Module, the enhancer and #4974 (ping on Boot 4.1.0). The same holds for an early application event (evt) and, except for #4974, for a BeanFactoryInitializer (bfi)."
  implication: "Changing only the moment cures both issues, so the hypothesis holds. An EARLIER moment cures it, so 'too early' is the wrong direction: the start happens in the middle of the creation of a bean."
- timestamp: 2027-01-01
  checked: "RUN: variant self (the check includes the current bean)"
  found: "postProcessBeforeInstantiation never starts the initialization any more. The fallback in postProcessAfterInitialization does, always with beans in creation. JPA and #4974 still fail, the decorator and the Module are still lost silently, and the enhancer in the main class is now lost too: the log has 'init begin' without 'init end', because Spring's preInstantiateSingleton swallows the exception (logs/4.2.0-5.4.4-plain/self/deco-enh.log line 15) and initialized is already true."
  implication: "Every BeanPostProcessor callback runs inside the creation of a bean, so a stricter check cannot find a safe moment there. It only hands over to the fallback, which is the behaviour before #5085."
- timestamp: 2027-01-01
  checked: "RUN: bfi with and without the fallback (bfiN) on Boot 4.1.0, application ping of #4974"
  found: "bfi fails: the trigger is the fallback after TaskExecutorConfiguration, while applicationTaskExecutor is in creation. bfiN starts."
  implication: "BeanFactoryInitializer comes after the bean bootstrapExecutor, so it is not before the first singleton, and the fallback fires first."

- timestamp: 2027-01-01
  checked: "RUN: SpringComponentRegistryBindHandlerAdvisorTest (the file of axon-5.4.4, unchanged since 869289343a) against every variant on Boot 3.5.16 and 4.2.0 (debug/test1.txt), and a derived form that reports its three behaviours apart (debug/tests/three)"
  found: "5.4.4, bfi, bfiN, evt, evtN, late, name and the hook: all three behaviours hold. self and first (5.4.4 with only the new moment removed): none holds, BeanCurrentlyInCreationException for bindHandlerAdvisor, trigger 'after initialization of advisorDeclaration'."
  implication: "No earlier moment brings back what #5085 cured. Including the current bean in the check does."
- timestamp: 2027-01-01
  checked: "RUN: the same test on the complete module state of 84c4b02dd0 (the parent of #5085) and of 869289343a, compiled in debug/state, and on the released 5.3.3 jars"
  found: "It PASSES on the parent and on #5085 (logs/state-84c4b02dd0-*.log), and fails on 5.3.3 (logs/rel-5.3.3-*.log) and on the class before 84c4b02dd0 (pre84)."
  implication: "Against the expectation in the brief, the test does not fail right before #5085: its parent commit had already cured this test with a special rule for bind handler advisors. #5085 replaced that rule by the new moment. The test therefore guards the moment only on a class without that rule, which 5.4.4 is."
- timestamp: 2027-01-01
  checked: "A flaw of my own setup: the derived program first ran outside JUnit and failed even with the unmodified jar"
  found: "UpdateCheckerConfigurationEnhancer adds start handlers outside JUnit, and the bare context of the test has no AxonConfiguration. Under JUnit the derived form agrees with the original."
  implication: "Only the results under JUnit count (test1.txt was written again)."

- timestamp: 2027-01-01
  checked: "RUN: applications that show what a moment breaks (debug/apps: adv, inj, filter, cyc, maininj, full), 12 variants, Boot 3.5.16 and 4.2.0 (debug/matrix2.txt, matrix4.txt)"
  found: "With the hook, full (JPA, own executor, decorator in the main class, handler, injected gateway) decorates, answers the command and stores 1 event in JPA. evt and bfi, which keep the fallback, bring back the failure that #5085 cured in a web application on Boot 4.2.0 (adv: logs/4.2.0-5.4.4-web/evt/adv.log:153), because the web server is created before both. Without the fallback (evtN, bfiN) a servlet filter with an injected CommandGateway fails. late fails for every bean with an injected Axon component. maininj (the main class needs the CommandGateway and declares the decorator) starts today with the decorator lost and fails with every moment outside a creation, as it already does today with spring.task.execution.mode=force."
  implication: "Only the moment right after registerBeanPostProcessors cured all cases and broke none but a real cycle that is hidden today."
- timestamp: 2027-01-01
  checked: "RUN: lookup of decorators, question 3: name, name+hook, jar+hook and cyc"
  found: "By name at the present moment: start fails with a cycle (logs/4.2.0-5.4.4-plain/name/deco.log:32). getBeansOfType at the hook: the decorator is applied. getBeansOfType at the hook with a decorator that has a cycle of its own: loud failure, not a silent loss (jar+hook/cyc.log:26). TRACE of the present moment: 'Ignoring match to currently created bean demoApplication' (trace/deco__logging...TRACE.log:473)."
  implication: "getBeansOfType only decides that the loss is silent, and only while a bean is in creation. It is not an independent cause."
- timestamp: 2027-01-01
  checked: "RUN: stack trace at the start of the initialization (variant stack)"
  found: "JPA: doGetBean line 322 (the depends-on loop) below finishBeanFactoryInitialization line 978 (LoadTimeWeaverAware), logs/4.2.0-5.4.4-jpa/stack/jpa.log:30,32. Usual application: line 951 (bootstrapExecutor). Decorator: preInstantiateSingletons. Web: onRefresh, createWebServer."
  implication: "entityManagerFactory waits for dataSourceScriptDatabaseInitializer but is not marked as in creation, so isSafeToInitialize calls the moment safe."
- timestamp: 2027-01-01
  checked: "RUN: Boot 3.4.12 (jackson-annotations replaced by the 4.2.0 one, class path 3.4.12j), Boot 4.1.0 with Axon 5.3.3, and Axon 5.5.0-RC1 (matrix3.txt, matrix5.txt)"
  found: "Boot 3.4.12 fails without an own executor too, trigger dataSourceScriptDatabaseInitializer; the hook cures it. Axon 5.3.3 on Boot 4.1.0 fails for ping and the hook cures it; without the handler it silently uses the in-memory store, and the JPA store with the hook. 5.5.0-RC1 behaves like 5.4.4, with and without the hook."
  implication: "One defect, older than #5085. #5085 moved it from a dependency of the first bean to the first bean itself."

- timestamp: 2027-01-01
  checked: "Session manager: the cited log lines, the variant diffs, the control rows and the issue texts, read again after the debugger's report"
  found: "They match, with three limits. (a) late also starts both reproducers and ping of #4974, so the direction 'too early' is not disproved, only beside the point. (b) The hook of the trials is an ApplicationStartup step listener (debug/hook/src/TrialHook.java), a test device and not a callback that Spring offers to a library; with it the #5085 test ran only in the derived form (JUNIT n/a in test1.txt). (c) maininj with the hook fails with 'required a bean of type CommandGateway that could not be found', not with a cycle message."
  implication: "The root cause stands. The wording about the direction was too strong."

- timestamp: 2027-01-01
  checked: "READ: who starts work at this point in the refresh. Spring 7.1.0 AbstractApplicationContext.publishEvent line 445 and registerListeners lines 928-935 (debug/spring), PostProcessorRegistrationDelegate.registerBeanPostProcessors (debug/fix/src/spring-7.1.0-PPRD.java), Apache Dubbo 3.3.8 (debug/fix/src/dubbo-*.java)"
  found: "Spring keeps events that are published during the refresh and publishes them in registerListeners, after all BeanPostProcessors are registered and before any remaining singleton. Dubbo uses exactly this to initialize its configuration beans: ReferenceAnnotationBeanPostProcessor publishes a DubboConfigInitEvent from postProcessBeanFactory ('this is an early event, it will be notified at AbstractApplicationContext.registerListeners()'), and DubboConfigApplicationListener.init runs on it ('before loading non-lazy singleton beans'). Unordered BeanPostProcessors are all created before the first of them is registered, and SpringComponentRegistry is one of them."
  implication: "An early application event is an established way to start at the wanted moment. A BeanPostProcessor bean that starts the work in its creation runs without every unordered BeanPostProcessor, Axon's own included."
- timestamp: 2027-01-01
  checked: "RUN: variants evtK (present moment KEPT, an early application event added), a1 (the last BeanPostProcessor bean starts it), a2 (a1, and it registers the existing unordered BeanPostProcessors first) and msg (a bean with the reserved name messageSource starts it): matrix.sh, matrix2.sh and test.sh of debug/fix/tools"
  found: "All four give the same outcomes in all 43 application runs: #5461, #5462, the Module, the enhancer, #4974 and every web case hold; only cyc and maininj fail, as with the hook (debug/fix/logs/matrix-<variant>.txt, matrix2-<variant>.txt). The #5085 test passes with all four (debug/fix/logs/test5085-<variant>.txt). In a web application evtK still starts at tomcatServletWebServerFactory, as today."
  implication: "The early event alone (evt of the first trial) failed on the web only because the present moment had been removed. Kept together they cover each other. What separates the four candidates is what they break, so the next runs are applications made for that."

- timestamp: 2027-01-01
  checked: "RUN: applications made to break the candidates (matrix3.sh: 51 runs each for the jar, evtK, a1, a2, msg, bfiK, d, evtR; debug/fix/logs/matrix3-<variant>.txt)"
  found: "a1 loses every unordered BeanPostProcessor for the beans that the initialization creates: no Micrometer binding, no own unordered post-processor, no decoration by SpringComponentRegistry itself, and 47 'is not eligible for getting processed by all BeanPostProcessors' warnings on Boot 4.2.0, 45 on 3.5.16, where the jar has none (logs/4.2.0-5.4.4-act/a1/beans.log:92 and :16). Transactions, async, method validation and bound properties survive. a2, msg, evtK, evtR and bfiK lose nothing there and add no warning. An own messageSource or conversionService that needs an Axon component fails with the jar too. bfiK keeps the later moment, after the conversionService and the default placeholder resolver."
  implication: "a1 is out. a2 needs a bean that changes the order of other BeanPostProcessors, and msg takes a name that Spring reserves, so both are tricks next to the event."
- timestamp: 2027-01-01
  checked: "RUN: Boot's own ways to make the entity manager factory use applicationTaskExecutor: spring.data.jpa.repositories.bootstrap-mode=deferred and spring.jpa.bootstrap=async (boot.sh, debug/fix/logs/boot-<variant>.txt), no own executor"
  found: "On Boot 3.5.16, 4.1.2 and 4.2.0 the jar and bfiK fail with 'applicationTaskExecutor is currently in creation' (logs/4.2.0-5.4.4-jpa/{jar,bfiK}/jpa-noexec__spring_jpa_bootstrap_async.log:19 and :43). evtK, a2, msg, d and evtR start. With a web server the jar starts as well."
  implication: "#4974 was closed because Boot 4.1.1 looks the executor up lazily (spring-projects/spring-boot#50801, READ), so it is needed only when the bootstrap really is asynchronous. Then the failure is still there on Boot 4.2.0. BeanFactoryInitializer comes after bootstrapExecutor and cannot cure it. This decides between bfiK and the event."
- timestamp: 2027-01-01
  checked: "RUN: plain Spring application without Boot and without a placeholder bean (noboot, noboot-works), debug/fix/logs/noboot-works.txt"
  found: "noboot-works starts today with the decorator applied and @Value('${demo.greeting}') resolved. With evtK, a2 and msg the same bean silently receives the text '${demo.greeting}' (logs/4.2.0-5.4.4-plain/evtK/noboot-works.log:4). evtR, which registers the default resolver of Spring first when there is none, and bfiK keep 'hello' (evtR/noboot-works.log:4)."
  implication: "The early event alone breaks an application that works today. The resolver is worth its place. In Boot, PropertyPlaceholderAutoConfiguration always supplies one."
- timestamp: 2027-01-01
  checked: "RUN: an own applicationEventMulticaster with an executor and the role infrastructure (multi-trace, multi-dep), variant evtP = evtK without supportsAsyncExecution() == false. The first application for this (multi-infra) printed a thread name that proves nothing and does not count."
  found: "With evtP the initialization runs on another thread while the main thread already creates singletons (logs/4.2.0-5.4.4-plain/evtP/multi-trace.log:60), and an application with an injected CommandGateway that starts today fails, 3 of 3 rounds on 4.2.0 and 1 of 1 on 3.5.16 (evtP/multi-dep-round1.log:39). evtK starts in all rounds (debug/fix/logs/multi-dep.txt)."
  implication: "The listener has to refuse asynchronous execution."
- timestamp: 2027-01-01
  checked: "RUN: evtR (present moment kept, early event, synchronous, default placeholder resolver) in all 94 runs of matrix.sh, matrix2.sh and matrix3.sh, in boot.sh, in the #5085 test and under @SpringBootTest with the mock web environment"
  found: "Against the jar, only maininj gets worse (starts today with the decorator lost, fails with evtR). #5461, #5462, the Module, the enhancer, #4974, Boot 3.4.12, Flyway and the lazy JPA application are cured, and nothing else changes. Under @SpringBootTest a web application with JPA and an own executor fails today, although it starts in production, and passes with evtR (debug/fix/logs/sbt, sbt-evtR.txt). In a parent and child context the child's decorator is now applied."
  implication: "evtR is the candidate for upstream/main."
- timestamp: 2027-01-01
  checked: "RUN: maininj. Variants of the application: -static, -lazy, -only, -mod, and the unmodified jar with mode=force and on the web"
  found: "maininj fails today in the same words with spring.task.execution.mode=force and with a web server: 'Parameter 0 of constructor in demo.DemoApplication required a bean of type CommandGateway that could not be found' (logs/4.2.0-5.4.4-plain/jar/maininj__spring_task_execution_mode_force.log:25, logs/4.2.0-5.4.4-web/jar/maininj.log:25, evtR: logs/4.2.0-5.4.4-plain/evtR/maininj.log:32). With a static @Bean method, an ObjectProvider, or the decorator in another class it starts and decorates (evtR/maininj-{static,lazy,only}.log)."
  implication: "The main class needs the gateway, the gateway needs the bus, and the bus needs the decorator of the main class. No moment can solve that. The message does not name the cycle."
- timestamp: 2027-01-01
  checked: "RUN: upstream/main f8211a24f0 (git archive, debug/fix/axon/{base,fix,bfi,evtonly}), unit tests of extensions/spring/spring and spring-boot-autoconfigure, with five new tests in every tree (suite.sh, debug/fix/logs/mvn-<tree>-test.log)"
  found: "294 and 194 tests in every tree, 21 and 7 skipped. base: 4 failures, all new tests (#5461, #5462 twice, asynchronous multicaster); the placeholder test passes. fix (evtR): 0 failures. bfi: 0 failures. evtonly (the event without the other two parts): 2 failures, the placeholder and the asynchronous multicaster."
  implication: "No existing test changes its result, and each part of the change has a test that fails without it."
- timestamp: 2027-01-01
  checked: "RUN: integration tests of the two modules (it.sh) and spring-boot-compatibility-tests (compat.sh), base against fix"
  found: "93 integration tests in both trees, 0 failures, 7 skipped (debug/fix/logs/mvn-{base,fix}-it.log). ApplicationContextStartupTest passes in both trees on Boot 3.5.16 and 4.2.1 (mvn-{base,fix}-compat.log). With -Dspring.boot.version=4.1.0 the build fails in both trees, because in one reactor the option also reaches spring-boot-autoconfigure, whose tests need Boot 3; that run says nothing."
  implication: "No difference between the trees."
- timestamp: 2027-01-01
  checked: "RUN: the packaged 5.5.0-SNAPSHOT jars of base and fix with 27 application runs each on Boot 3.5.16, 4.1.0 and 4.2.0 (port.sh, debug/fix/logs/port-base.txt, port-fix.txt)"
  found: "base shows #5461, #5462 and #4974 on upstream/main. fix cures all three, the Module, the enhancer and JPA with deferred bootstrap. The only run that gets worse is maininj."
  implication: "The port behaves as the trial variant evtR."

- timestamp: 2027-01-01
  checked: "RUN by the session manager: variant bl (bfiK with @Lazy EntityManagerFactory) through all applications of the trial (fix/logs/*-bl.txt), and ported to upstream/main (tree fix/axon/lazy, diff fix/axon/lazy.diff)"
  found: "Same outcome as evtR in 101 shared runs; only maininj is worse than the unmodified jar. Unit tests 294 and 195 run, 0 failed (logs/mvn-lazy-test.log:149,811), one of them the new JpaDeferredBootstrapTest, which fails with the BeanFactoryInitializer alone (logs/mvn-lazy-red.log:115). Integration tests 93 run, 0 failed. Compatibility tests pass on Boot 3.5.16 and 4.2.1. Packaged jars: 27 runs, identical to fix.diff."
  implication: "The JPA cases that bfiK leaves failing need only one annotation. Variant d changed the component type of a public record and would break the API; @Lazy does not."
- timestamp: 2027-01-01
  checked: "RUN by the session manager: two EntityManagerFactory beans without a primary one (fix/logs/jpa-two.txt), and a decorator that injects applicationTaskExecutor (fix/logs/deco-exec.txt)"
  found: "Two factories: the start fails before and after, but with @Lazy the message no longer names the parameter of Axon ('A component required a single bean'). Decorator with the executor: lost silently with the unmodified jar, bfiK and bl on Boot 3.5.16 and 4.2.0, applied with evtR and, unmodified, with a web server."
  implication: "The silent loss of #5462 also happens without an own Executor bean. Of the two changes only evtR removes it, because no bean is in creation at its moment."

- timestamp: 2027-01-01
  checked: "RUN by the session manager: bfiX, bfiY (bfiX without the start in postProcessAfterInitialization), bfiY2, evtB and bln (fix/boot2/logs/matrix*.txt, boot-*.txt, test5085*.txt, compared by tools/cmp.py)"
  found: "bfiX cures every JPA case and the decorator with the executor. It breaks an executor or TaskDecorator that needs the gateway and loses a decorator for the executor itself, both only without a web server. evtB (early event with Boot, BeanFactoryInitializer without it) keeps these and needs no placeholder resolver. bln makes the lost decorator a startup failure. Integration test EventProcessorPropertiesAndDefinitionInteractionIT$OverlappingBeanAssignmentConfigurationTest fails with bfiX in two runs (logs/mvn-bfiX-it.log:955, mvn-bfiX-it-repeat.log:382): it expects a wrapped exception, and AxonConfigurationException now arrives directly."
  implication: "Spring creates the bootstrap executor before BeanFactoryInitializer. A decorator that needs the executor and an executor that needs Axon cannot both work with a start tied to that point."
- timestamp: 2027-01-01
  checked: "RUN by the session manager: bfiD through the same applications, plus customizer, deco-of-servlet, and WebFlux on Boot 3.5.16 and 4.2.0 (fix/boot2/logs/*-bfiD.txt, matrix5-*.txt, matrix6-webflux.txt). The first six rows of bfiD were invalid, because the script had not applied the change, and were deleted and repeated"
  found: "In creation at the start: nothing, or only Axon's own axonInitializer bean in servlet applications. WebFlux needs no second point, since it creates web filters with the other singletons. A variant with only the ServletContextInitializer dependency (bfiD1) starts Axon while tomcatServletWebServerFactory is in creation and fails for a WebServerFactoryCustomizer that needs the gateway, so both dependencies are needed. ServletInitializationTest fails without the servlet part (logs/mvn-bfiDr-red.log, 2 of 2) and passes with it. All tests: logs/mvn-bfiD-it.log."
  implication: "postProcessBeforeInstantiation can go without a redesign."
- timestamp: 2027-01-01
  checked: "READ by the session manager: Axon 4.13.2 (AxonAutoConfiguration, SpringConfigurer, SpringAxonConfiguration), AbstractBeanFactory v6.2.19 lines 305-337, Spring Boot v4.1.0 how-to data-access.adoc:387, Spring Integration, Spring Cloud Stream, Camel, Spring Modulith (copies in fix/boot2/src)"
  found: "Axon 4 declared its components as plain @Bean methods and built the configuration when the first one asked for it. In Axon 5 the components are known only after the enhancers ran, and enhancers are beans with dependencies (JpaEventStoreAutoConfiguration:80 needs the EntityManagerFactory). Spring resolves depends-on before it marks a bean as in creation. Spring Boot documents the depends-on technique for a component that JPA uses. None of the four libraries starts from postProcessBeforeInstantiation in the classes read."
  implication: "A start on demand, as in Axon 4, needs the component definitions before the enhancers run, which is a redesign."

Reproducers and class paths: `scratchpad/deco/review2/v/{jpa,deco,deco-mod,deco-enh}` and `scratchpad/deco/review/v`
hold the sources, `scratchpad/deco/review/cp/<boot>-<axon>-<kind>/cp` the class paths, `scratchpad/deco/review/r.sh` is
the runner, and a changed class goes in front of the class path as in `scratchpad/deco/trig`. `scratchpad` is
`scratchpad`. The JDK is
`/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home`, and the local Maven repository is
`scratchpad/deco/m2`.

## Resolution

root_cause: "SpringComponentRegistry starts its initialization from BeanPostProcessor callbacks, and Spring calls these only while it creates a bean. isSafeToInitialize treats the moment as safe because it leaves out the bean that is being created, and because a bean that waits for its depends-on bean is not marked as in creation. The enhancers and decorator lookups then need that half-created bean. Two conditions together give the JPA failure: this moment, and an enhancer that needs the bean (directly or through entityManagerFactory). Two conditions together give the silent loss: this moment, and getBeansOfType, which skips a bean whose creation hits a bean in creation."
fix: "none, diagnosis only (third-party framework)"
verification: "The unmodified class with initialize() called at a moment with no bean in creation cures #5461, #5462 and #4974, three repeats each, Boot 3.5.16, 4.1.0 and 4.2.0 (debug/repeat.txt)"
oracle_type: specified
files_changed: []
