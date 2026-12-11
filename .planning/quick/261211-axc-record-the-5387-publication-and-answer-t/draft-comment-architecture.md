On the architecture finding of the CodeRabbit review of 4555efa250: with the `AggregateBasedJpaEventStorageEngine`, the
value of an event's single tag is the identifier of its aggregate. When a switch changes that value, the new events of
an entity are stored under a new identifier with a sequence that starts again. Criteria that match both values read the
two streams one after the other, in no defined order, and an append under one identifier is not checked against the
events appended under the other. 8b12b4b139 says so in the migration note, with the consequence that with this engine
the resolver has to be registered before the first event is stored.

Unlike the conflict statement that 96d4593207 removed, here the migration option does not keep one aggregate history, so
the note names this storage instead of leaving it out.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
