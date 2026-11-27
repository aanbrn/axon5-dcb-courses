// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.capture

import io.github.aanbrn.courses.contracts.kernel.Rejection
import org.axonframework.messaging.commandhandling.CommandMessage
import org.axonframework.messaging.core.Message
import org.axonframework.messaging.core.MessageHandlerInterceptor
import org.axonframework.messaging.core.MessageHandlerInterceptorChain
import org.axonframework.messaging.core.MessageStream
import org.axonframework.messaging.core.unitofwork.ProcessingContext

/**
 * Hands the rejection code of a command's result to the decision capture, so that the record of the attempt names the
 * rule that rejected it (D-02).
 *
 * A business rejection is a returned value and appends nothing, so the event store never sees it. This interceptor
 * watches the result of the command instead: when the result payload is a [Rejection], it puts the code on the
 * processing context under [DecisionCaptureKeys.REJECTION_CODE], and the capture copies it into the record when the
 * unit of work ends. It never changes the result, so the command answers exactly as it would without it.
 *
 * It is registered outside every other command interceptor, so it also sees the results that they answer themselves,
 * such as the `idempotency-key-reused` of the idempotency interceptor.
 */
class RejectionCodeInterceptor : MessageHandlerInterceptor<CommandMessage> {

    /**
     * Passes [message] on and notes the code of a rejection the result carries.
     *
     * @param message the command being handled
     * @param context the unit of work of the command, which the capture reads when it ends
     * @param interceptorChain the rest of the handling
     * @return the result stream of the rest of the handling, unchanged
     */
    override fun interceptOnHandle(
        message: CommandMessage,
        context: ProcessingContext,
        interceptorChain: MessageHandlerInterceptorChain<CommandMessage>,
    ): MessageStream<*> =
        interceptorChain.proceed(message, context).cast<Message>().onNext { entry ->
            val result = entry.message().payload()
            if (result is Rejection) {
                context.putResource(DecisionCaptureKeys.REJECTION_CODE, result.code.value)
            }
        }
}
