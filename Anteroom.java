import java.net.ServerSocket;
import java.net.Socket;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;

/**
 * 接待室线程：
 * 负责监听客户端连接请求，校验昵称唯一性，创建ClientHandler并加入客户端列表
 */
public class Anteroom extends Thread {
    // 服务器的ServerSocket（用于接收客户端连接）
    private ServerSocket serverSocket;

    /**
     * 构造方法：绑定服务器的ServerSocket
     */
    public Anteroom(ServerSocket serverSocket) {
        this.serverSocket = serverSocket;
    }

    /**
     * 线程核心逻辑：循环等待客户端连接
     */
    public void run() {
        System.out.println("等待客户端连接...");

        // 服务器运行中则持续监听
        while (Server.isRunning) {
            Socket clientSocket = null;
            BufferedReader br = null;

            try {
                // 阻塞等待客户端连接
                clientSocket = serverSocket.accept();
                // 读取客户端发送的昵称（客户端连接后首先发送昵称）
                br = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                String nickname = br.readLine();

                // 校验昵称是否为空
                if (nickname == null || nickname.trim().isEmpty()) {
                    clientSocket.close(); // 关闭空昵称的连接
                    continue;
                }

                // 校验昵称是否重复（加锁保证clients列表不被修改）
                boolean isExist = false;
                synchronized (Server.lock) {
                    for (ClientHandler handler : Server.clients) {
                        if (handler.getNickname().equals(nickname)) {
                            isExist = true;
                            break;
                        }
                    }
                }

                // 昵称重复：返回错误信息并关闭连接
                if (isExist) {
                    clientSocket.getOutputStream().write("ERR:昵称已存在\n".getBytes());
                    clientSocket.close();
                    continue;
                }

                // 昵称合法：创建ClientHandler并加入客户端列表
                ClientHandler newClient = new ClientHandler(clientSocket, nickname);
                synchronized (Server.lock) {
                    Server.clients.add(newClient);
                }
                // 广播新用户加入消息
                Server.broadcast("SYS:" + nickname + "加入聊天室");

            } catch (IOException e) {
                // 服务器停止时的异常无需处理
                if (!Server.isRunning) {
                    System.out.println("服务器已关闭");
                }
            }
        }
    }
}