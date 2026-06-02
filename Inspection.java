/**
 * 巡检线程：
 * 每3秒检查一次所有客户端的连接状态，清理离线客户端
 */
public class Inspection extends Thread {
    public void run() {
        System.out.println("巡检线程已启动，每3秒检查一次客户端状态");

        // 服务器运行中则持续巡检
        while (Server.isRunning) {
            try {
                Thread.sleep(3000); // 每3秒执行一次
                // 加锁遍历客户端列表（倒序遍历避免索引异常）
                synchronized (Server.lock) {
                    for (int i = Server.clients.size() - 1; i >= 0; i--) {
                        ClientHandler h = Server.clients.get(i);
                        // 客户端连接关闭则清理
                        if (h == null || h.isClosed()) {
                            System.out.println("Cleaning up offline client");
                            System.out.println("【自动清理】" + h.getNickname() + " 已离线");
                            Server.removeClient(h);
                        }
                    }
                }
            } catch (InterruptedException e) {
                // 线程被中断时停止巡检
                System.out.println("巡检线程已停止");
                break;
            } catch (Exception e) {
                System.out.println("巡检线程异常");
            }
        }
    }
}