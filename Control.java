import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;

/**
 * 管理员指令线程：
 * 接收控制台输入的管理员指令，执行对应操作（关闭服务器、踢人、统计人数、列用户、广播）
 */
public class Control extends Thread {
    @Override
    public void run() {
        // 打印可用指令提示
        System.out.println("管理员线程已启动，可用命令：exit / kick 昵称 / count / chatter/ broadcast");
        // 读取控制台输入
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        // 服务器运行中则持续监听指令
        while (Server.isRunning) {
            try {
                String cmd = br.readLine();
                if (cmd == null) break; // 输入为空则退出循环
                cmd = cmd.trim(); // 去除首尾空格

                // 1. exit指令：关闭服务器
                if ("exit".equalsIgnoreCase(cmd)) {
                    System.out.println("正在关闭服务器...");
                    Server.stopServer();
                    break; // 退出指令监听循环
                }

                // 2. kick 昵称：踢出指定用户
                if (cmd.startsWith("kick ")) {
                    // 截取昵称部分（去掉"kick "前缀）
                    String nick = cmd.substring(5).trim();
                    boolean found = false;

                    // 加锁遍历客户端列表
                    synchronized (Server.lock) {
                        for (ClientHandler h : Server.clients) {
                            if (h.getNickname().equals(nick)) {
                                h.close(); // 关闭该客户端连接
                                Server.removeClient(h); // 从列表移除
                                Server.broadcast("SYS:管理员踢出 " + nick); // 广播踢人消息
                                found = true;
                                break;
                            }
                        }
                    }
                    // 未找到用户则提示
                    if (!found) {
                        System.out.println("未找到用户： " + nick);
                    }
                    continue; // 处理下一条指令
                }

                // 3. count指令：显示当前在线人数
                if ("count".equalsIgnoreCase(cmd)) {
                    synchronized (Server.lock) {
                        System.out.println("当前在线人数： " + Server.clients.size());
                    }
                    continue;
                }

                // 4. chatter指令：列出所有在线用户昵称
                if ("chatter".equalsIgnoreCase(cmd)) {
                    synchronized (Server.lock) {
                        if (Server.clients.isEmpty()) {
                            System.out.println("无在线用户");
                        } else {
                            System.out.println("在线用户列表：");
                            for (int i = 0; i < Server.clients.size(); i++) {
                                System.out.println((i + 1) + ". " + Server.clients.get(i).getNickname());
                            }
                        }
                    }
                    continue;
                }

                // 5. broadcast指令：管理员广播公告
                if ("broadcast".equalsIgnoreCase(cmd)) {
                    System.out.print("请输入广播内容：");
                    String content = br.readLine();
                    // 校验广播内容是否为空
                    if (content == null || content.trim().isEmpty()) {
                        System.out.println("广播内容不能为空");
                        continue;
                    }
                    // 构造广播消息并发送
                    String broadcastMsg = "SYS:【管理员公告】" + content;
                    Server.broadcast(broadcastMsg);
                    System.out.println("广播发送成功！");
                    continue;
                }

                // 未知指令提示
                System.out.println("未知命令：" + cmd);
                System.out.println("可用命令：exit, kick, count, chatter");

            } catch (IOException e) {
                System.out.println("管理员命令线程异常");
            }
        }
    }
}