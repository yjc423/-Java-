import java.io.PrintWriter;
import java.net.Socket;

/**
 * 消息发送线程：
 * 每个客户端对应一个Sender，提供send方法向客户端发送消息
 */
public class Sender extends Thread {
    // 客户端Socket
    private Socket socket;
    // 字符输出流：向客户端发送消息（自动刷新）
    private PrintWriter pw;

    /**
     * 构造方法：初始化输出流
     */
    public Sender(Socket socket) {
        this.socket = socket;
        try {
            // 第二个参数true表示自动刷新缓冲区
            pw = new PrintWriter(socket.getOutputStream(), true);
        } catch (Exception e) {
            System.out.println("发送错误");
        }
    }

    /**
     * 向客户端发送消息
     * @param msg 要发送的消息
     */
    public void send(String msg) {
        if (pw != null) {
            pw.println(msg); // 发送消息（换行符作为消息结束标识）
        }
    }

    /**
     * 线程核心逻辑：保持线程存活，等待中断
     */
    public void run() {
        while (!isInterrupted()) {
            try {
                Thread.sleep(1000); // 休眠1秒，减少CPU占用
            } catch (InterruptedException e) {
                // 线程被中断时退出循环
                break;
            }
        }
    }
}