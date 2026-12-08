On the two architecture findings:

Conflict check of a creation without loading: correct. A creation command that an entity handles without loading first is checked only against the tags of the first tagged event it appends, which have the values of the active resolver. 71c3dacef6 adds this to the migration note, with the advice to register the resolver before the first event is stored when an application has such commands.

Tracing of historical events: no code change. The resolver deliberately rejects tagged members it does not support, such as a property of a companion object, wherever tags are resolved, as the documentation states, so switching to it assumes that the tagged members of the payload types are supported ones. For an event type that is still appended, this shows on its first append after the switch; for one that is only handled anymore, it shows in a traced event handler with event-tag enrichment on. The remedy is the same in both cases: move the tag to a supported member.

_Edited: removed the claim that criteria matching both tag values guard the conflict check of a command that sources with them; it does not hold on aggregate-based storage, see the review thread on the migration note._

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
