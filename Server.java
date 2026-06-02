import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/**
 * 服务器核心类：
 * 1. 维护服务器运行状态、客户端连接列表
 * 2. 提供广播、移除客户端、停止服务器等核心方法
 * 3. 启动服务器并初始化核心线程
 */
public class Server {
    // 服务器监听端口9999
    public static final int PORT = 9999;
    // 服务器运行状态标识（true=运行中，false=停止）
    public static boolean isRunning = true;
    // 存储所有在线客户端的Handler列表
    public static List<ClientHandler> clients = new ArrayList<>();
    // 线程安全锁：保证多线程操作clients列表时的原子性
    public static final Object lock = new Object();

    /**
     * 服务器入口方法
     */
    public static void main(String[] args) {
        try {
            // 创建ServerSocket，绑定端口并监听
            ServerSocket serverSocket = new ServerSocket(PORT);
            System.out.println("服务器启动成功，监听端口： " + PORT);

            // 启动3个核心线程：
            // 1. Anteroom：等待并处理客户端连接请求
            // 2. Control：管理员指令处理线程
            // 3. Inspection：客户端状态巡检线程
            new Anteroom(serverSocket).start();
            new Control().start();
            new Inspection().start();

        } catch (Exception e) {
            System.out.println("服务器启动失败");
        }
    }

    /**
     * 广播消息：向所有在线客户端发送统一消息
     * @param message 要广播的内容
     */
    public static void broadcast(String message) {
        // 加锁保证遍历/操作clients列表时不被其他线程修改
        synchronized (lock) {
            for (ClientHandler handler : clients) {
                handler.sendMsg(message);
            }
        }
    }

    /**
     * 移除客户端（下线处理）
     * @param handler 要移除的客户端Handler
     */
    public static void removeClient(ClientHandler handler) {
        synchronized (lock) {
            clients.remove(handler);
        }
        // 控制台打印下线日志
        System.out.println( "【下线】" + handler.getNickname() + " 已退出聊天室");
        // 广播该客户端离线消息
        broadcast("SYS:" + handler.getNickname() + " 离线");
    }

    /**
     * 停止服务器：
     * 1. 修改运行状态为停止
     * 2. 关闭所有客户端连接
     * 3. 清空客户端列表
     */
    public static void stopServer() {
        isRunning = false;
        synchronized (lock) {
            for (ClientHandler handler : clients) {
                handler.close();
            }
            clients.clear();
        }
        System.out.println("服务器已停止");
    }
}

/**
 * 客户端处理器：
 * 每个客户端连接对应一个ClientHandler实例
 * 负责管理该客户端的Socket、昵称、消息接收/发送线程
 */
class ClientHandler {
    // 客户端Socket连接
    private Socket socket;
    // 客户端昵称
    private String nickname;
    // 消息接收线程（接收客户端发来的消息）
    private Receiver receiver;
    // 消息发送线程（向客户端发送消息）
    private Sender sender;
    // 连接关闭标识
    private boolean closed = false;

    /**
     * 构造方法：初始化客户端连接
     * @param socket 客户端Socket
     * @param nickname 客户端昵称
     */
    public ClientHandler(Socket socket, String nickname) {
        this.socket = socket;
        this.nickname = nickname;
        // 初始化接收/发送线程
        this.receiver = new Receiver(socket, this);
        this.sender = new Sender(socket);
        // 启动线程
        receiver.start();
        sender.start();
        // 控制台打印上线日志
        System.out.println("【上线】" + nickname + " 加入聊天室");
    }

    /**
     * 获取客户端昵称
     */
    public String getNickname() {
        return nickname;
    }

    /**
     * 向客户端发送消息
     * @param msg 要发送的消息
     */
    public void sendMsg(String msg) {
        sender.send(msg);
    }

    /**
     * 判断客户端连接是否关闭
     */
    public boolean isClosed() {
        return closed || socket.isClosed();
    }

    /**
     * 关闭客户端连接：
     * 1. 中断接收/发送线程
     * 2. 关闭Socket
     * 3. 标记为已关闭
     */
    public void close() {
        if (closed) return; // 避免重复关闭
        try {
            receiver.interrupt();
            sender.interrupt();
            socket.close();
        } catch (Exception e) {
        } finally {
            closed = true;
        }
    }
}