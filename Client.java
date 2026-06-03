import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.Socket;

/**
 * 聊天室客户端主类
 * 实现图形化界面，处理用户交互，管理连接和消息收发线程
 */
public class Client extends JFrame implements ActionListener {
    // 客户端与服务器通信的Socket对象
    private Socket socket;
    // 用户昵称（连接服务器时发送给服务端）
    private String nickname;

    // 界面组件定义
    private JTextArea chatArea;     // 聊天消息显示区域（不可编辑）
    private JTextField inputField;  // 消息输入框
    private JTextField nameField;   // 昵称输入框
    private JButton connectBtn;     // 连接服务器按钮
    private JButton sendBtn;        // 发送消息按钮

    // 消息收发线程实例
    private Sender sender;
    private Receiver receiver;

    /**
     * 构造方法：初始化客户端界面
     * 配置窗口属性、创建并布局所有界面组件
     */
    public Client() {
        // 窗口基础设置
        setTitle("全民大讨论聊天室");  // 窗口标题
        setSize(500, 400);            // 窗口大小（宽x高）
        setDefaultCloseOperation(EXIT_ON_CLOSE); // 关闭窗口时退出程序
        setLayout(null);              // 禁用默认布局，使用绝对定位

        // ========== 昵称输入区域 ==========
        // 昵称标签
        JLabel labelName = new JLabel("昵称：");
        labelName.setBounds(20, 20, 60, 30); // 坐标(x,y) + 大小(宽,高)
        add(labelName);                      // 添加到窗口

        // 昵称输入框
        nameField = new JTextField();
        nameField.setBounds(70, 20, 120, 30);
        add(nameField);

        // 连接服务器按钮
        connectBtn = new JButton("连接服务器");
        connectBtn.setBounds(200, 20, 120, 30);
        connectBtn.addActionListener(this); // 绑定点击事件监听器
        add(connectBtn);

        // ========== 聊天显示区域 ==========
        chatArea = new JTextArea();
        chatArea.setEditable(false);        // 设置为不可编辑（仅显示）
        JScrollPane scroll = new JScrollPane(chatArea); // 添加滚动条
        scroll.setBounds(20, 60, 440, 230);
        add(scroll);

        // ========== 消息输入区域 ==========
        // 消息输入框
        inputField = new JTextField();
        inputField.setBounds(20, 300, 320, 30);
        add(inputField);

        // 发送按钮
        sendBtn = new JButton("发送");
        sendBtn.setBounds(350, 300, 110, 30);
        sendBtn.addActionListener(this);    // 绑定点击事件监听器
        add(sendBtn);
    }

    /**
     * 按钮点击事件处理方法（实现ActionListener接口）
     * 根据点击的按钮执行对应逻辑
     * @param e 事件对象（包含事件源信息）
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == connectBtn) {
            connectToServer();  // 点击连接按钮：执行连接服务器逻辑
        } else if (e.getSource() == sendBtn) {
            sendMsg();          // 点击发送按钮：执行发送消息逻辑
        }
    }

    /**
     * 连接服务器核心逻辑
     * 验证昵称、创建Socket连接、启动收发线程、发送昵称
     */
    private void connectToServer() {
        // 获取并去除昵称前后空格，trim()去除空格
        nickname = nameField.getText().trim();
        // 昵称空值校验
        if (nickname.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入昵称！"); // 弹窗提示
            return; // 终止方法执行
        }

        try {
            // 创建Socket，连接本地服务器（127.0.0.1）的9999端口
            socket = new Socket("127.0.0.1", 9999);

            // 初始化并启动收发线程
            sender = new Sender(socket);       // 消息发送线程
            receiver = new Receiver(socket, this); // 消息接收线程（传入当前客户端实例）
            sender.start();    // 启动发送线程
            receiver.start();  // 启动接收线程

            // 连接成功后，先发送昵称给服务器（用于标识用户）
            sender.send(nickname);

            // 连接按钮和昵称输入框关了（防止重复连接）
            connectBtn.setEnabled(false);
            nameField.setEnabled(false);

        } catch (Exception ex) {
            // 捕获连接异常（如服务器未启动、端口错误等），显示失败提示
            chatArea.append("❌ 连接失败！\n");
        }
    }

    /**
     * 发送消息逻辑
     * 获取输入框内容、判空、调用Sender发送、清空输入框
     */
    private void sendMsg() {
        // 获取输入框内容并去除前后空格
        String content = inputField.getText().trim();
        // 空消息不发送
        if (content.isEmpty()) return;

        // 调用Sender的send方法发送消息
        sender.send(content);
        // 清空输入框，提升用户体验
        inputField.setText("");
    }

    /**
     * 显示收到的消息（供Receiver线程调用）
     * 将消息追加到聊天显示区域
     * @param msg 服务器推送的消息内容
     */
    public void showMessage(String msg) {
        chatArea.append(msg + "\n"); // 追加消息并换行
    }

    /**
     * 主方法：程序入口
     * 创建客户端实例并显示窗口
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args) {
        new Client().setVisible(true); // 创建Client对象并显示窗口
    }
}