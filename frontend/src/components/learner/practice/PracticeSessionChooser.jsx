import ActionButton from "../../common/ActionButton.jsx";

export default function PracticeSessionChooser({ session, onResume, onStart, starting }) {
  return (
    <section className="rounded-2xl border border-zinc-800 bg-zinc-900/50 p-6 space-y-4">
      <h1 className="text-xl font-semibold text-white">
        {session ? "Bạn có phiên luyện nói đang dở" : "Bắt đầu luyện nói"}
      </h1>
      {session && (
        <>
          <p className="text-sm text-zinc-300">
            {session.topicName} · Đã nộp {session.answers.length}/{session.questions.length} câu.
          </p>
          {session.answers.length > 0 && (
            <details className="text-sm text-zinc-300">
              <summary className="cursor-pointer">Xem lại các câu đã nộp</summary>
              <ul className="mt-3 space-y-3">
                {session.answers.map((answer) => (
                  <li key={answer.questionId} className="rounded-lg bg-zinc-800/60 p-3">
                    <p className="font-semibold text-white">{answer.question}</p>
                    <p className="whitespace-pre-wrap">{answer.userAnswer}</p>
                    {answer.feedback && <p className="mt-1 whitespace-pre-wrap">{answer.feedback}</p>}
                    {answer.score != null && <p className="mt-1">Điểm: {answer.score}</p>}
                  </li>
                ))}
              </ul>
            </details>
          )}
        </>
      )}
      <div className="flex flex-wrap gap-3">
        {session && (
          <ActionButton variant="add" onClick={onResume} disabled={starting}>
            Tiếp tục phiên đang dở
          </ActionButton>
        )}
        <ActionButton variant={session ? "primary" : "add"} onClick={onStart} disabled={starting}>
          {starting ? "Đang tạo phiên..." : "Bắt đầu phiên mới"}
        </ActionButton>
      </div>
    </section>
  );
}
