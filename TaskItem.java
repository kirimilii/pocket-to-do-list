/**
 * 할 일 1개 나타내는 데이터 클래스
 * text: 할 일 내용
 * done: 완료 여부 (체크박스 체크 상태)
 */
public class TaskItem {
    private String text;
    private boolean done;

    public TaskItem(String text, boolean done) {
        this.text = text;
        this.done = done;
    }

    public String getText()        { return text; }
    public void setText(String t)  { this.text = t; }

    public boolean isDone()        { return done; }
    public void setDone(boolean d) { this.done = d; }

    @Override
    public String toString() {
        return text;
    }
}
