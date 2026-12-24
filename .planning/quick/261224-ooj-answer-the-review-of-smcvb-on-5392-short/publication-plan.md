# Publication plan of the answer to smcvb's review of #5392

Every step waits for the author's approval of the final diff and texts. Upstream worktree
`/Users/afanasyev/.cache/af-5372/wt`, branch `enhancement/5372/resolve-record-component-once`.

1. Right before publishing: re-read #5392 (pull request, reviews, review comments, issue comments) and #5372 with GET,
   and repeat the competing-work search. Stop and report on any change.
2. `git -C /Users/afanasyev/.cache/af-5372/wt push origin enhancement/5372/resolve-record-component-once`, a
   fast-forward from `724ebe0656`, never with force. Confirm with `git ls-remote origin` that the fork branch is at the
   local head.
3. Check that every SHA named in a draft is a commit of the pushed head after `724ebe0656`
   (`git merge-base --is-ancestor <sha> origin/enhancement/5372/resolve-record-component-once`); stop on any miss.
4. Only if `drafts/body-5392.md` exists: `gh pr edit 5392 --body-file drafts/body-5392.md` right after the push, then
   read the body back and compare. (No body draft exists: the live body covers every removed point.)
5. The four replies through the review-comment reply API
   (`gh api --method POST repos/AxonIQ/AxonFramework/pulls/5392/comments/<root>/replies -F body=@<file>`), with
   roots 5044155577 (`reply-5044155577.md`), 5044184102 (`reply-5044184102.md`), 4966572661 (`reply-5044199123.md`,
   the thread of 5044199123) and 5044249028 (`reply-5044249028.md`). Each paragraph is one line already. Read each back.
6. `gh pr comment 5392 --body-file drafts/comment-review-6458130240.md`, read back.
7. As a separate action: the "Re-request review" button for smcvb in the author's signed-in browser session, because
   the API returns 404 for a contributor from a fork (UP-0020, 2026-12-18).
8. After CodeRabbit has reviewed the new head, read the body back: its generated summary still says that the release
   notes describe the tag changes, which is false once the pull request no longer touches them. If CodeRabbit did not
   rewrite that bullet, show the author a body edit that removes it.
9. Record the publication in UP-0020 and watch the fork CI of the new head.
