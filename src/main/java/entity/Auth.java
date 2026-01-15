/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package entity;

/**
 *
 * @author hp
 */
public class Auth {

    public static Login user = null; // lưu user đã đăng nhập

    // Kiểm tra đã đăng nhập chưa
    public static boolean isLogin() {
        return user != null;
    }

    // Kiểm tra quyền quản lý
    public static boolean isManager() {
        return isLogin() && "Quản lý".equalsIgnoreCase(user.getMaChucVu());
    }

    // Đăng xuất
    public static void clear() {
        user = null;
    }
}
