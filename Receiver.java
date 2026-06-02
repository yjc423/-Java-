import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.Socket;

/**
 * 消息接收线程：
 * 每个客户端对应一个Receiver，持续读取客户端发送的消息并广播
 */
public class Receiver extends Thread {
    // 客户端Socket
    private Socket socket;
    // 关联的ClientHandler
    private ClientHandler handler;
    // 字符输入流：读取客户端消息
    private BufferedReader br;

    /**
     * 构造方法：初始化输入流
     */
    public Receiver(Socket socket, ClientHandler handler) {
        this.socket = socket;
        this.handler = handler;
        try {
            br = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            // 创建“读取工具”，以后都用br来读客户端发的文字
        } catch (Exception e) {
            System.out.println("接收消息失败");
        }
    }

    /**
     * 线程核心逻辑：持续读取客户端消息
     */
    public void run() {
        try {
            String msg;
            //  死循环：一直读消息，直到客户端断开返回null
            while ((msg = br.readLine()) != null) {
                // 构造消息格式：MSG:昵称:内容，然后广播
                Server.broadcast("MSG:" + handler.getNickname() + ":" + msg);
            }
        } catch (Exception e) {
            // 客户端连接断开时打印
            System.out.println("【连接断开】" + handler.getNickname() );
        } finally {
            // 无论是否异常，最终移除客户端并关闭连接
            Server.removeClient(handler);
            handler.close();
        }
    }
}
