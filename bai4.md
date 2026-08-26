# Báo cáo: Lập Trình Lớp Phòng Vệ — Bảo Mật SQL & Chống Tràn Token Cho execute_sql_query Tool

## Phần 1: Tóm tắt yêu cầu và bối cảnh nghiệp vụ

Trong các hệ thống AI Agent hỗ trợ phân tích dữ liệu, việc tích hợp các công cụ tự động thực thi mã nguồn hoặc SQL tiềm ẩn nguy cơ bảo mật rất lớn. Cụ thể:
1. **Phá hoại dữ liệu thông qua Prompt Injection**: Kẻ tấn công có thể chèn các câu lệnh nguy hiểm để sửa đổi hoặc xóa cơ sở dữ liệu (`DROP`, `DELETE`, `UPDATE`, `ALTER`, `TRUNCATE`).
2. **Tràn bộ nhớ & DoS**: Các câu lệnh truy vấn dữ liệu thô không giới hạn số lượng bản ghi (ví dụ: `SELECT * FROM deliveries`) có thể làm sập hệ thống và làm đầy Context Window của LLM.

### Yêu cầu giải quyết:
- Xây dựng một lớp phòng thủ `SafeSqlValidator` để sàng lọc đầu vào trước khi thực thi.
- Triển khai 3 quy tắc chính: Chỉ chấp nhận câu lệnh `SELECT`, lọc bỏ triệt để các từ khóa và ký tự nguy hiểm, và ép buộc mệnh đề `LIMIT` tối đa là 100 bản ghi.

---

## Phần 2: Nhật ký trao đổi với AI

### 1. Câu lệnh (Prompt) gửi tới AI:
> "Chào AI, tôi cần thiết kế lớp phòng vệ Java có tên `SafeSqlValidator` với phương thức `public static String validateAndSanitize(String rawSql)`. Lớp này cần áp dụng 3 quy tắc phòng vệ chặt chẽ: Chỉ cho phép câu lệnh SELECT (không phân biệt hoa thường), từ chối các từ khóa SQL nguy hại (DROP, DELETE, UPDATE, INSERT, ALTER, TRUNCATE, GRANT, REVOKE, EXEC) cùng các ký tự comment (--, /*, */) hoặc dấu chấm phẩy, và cuối cùng là tự động cưỡng chế mệnh đề LIMIT không quá 100. Hãy viết mã nguồn Java và chuẩn bị kịch bản kiểm thử đầy đủ cùng với cấu trúc Maven Project."

### 2. Tóm tắt phản hồi từ AI:
- AI đã phân tích yêu cầu nghiệp vụ và phản hồi giải pháp tối ưu sử dụng Regular Expressions (Regex) để kiểm tra các từ khóa nhạy cảm và điều chỉnh mệnh đề `LIMIT` hiệu quả.
- AI đề xuất cấu trúc một project Spring Boot tiêu chuẩn với `pom.xml`, lớp xử lý logic `SafeSqlValidator.java`, và lớp chạy kiểm thử `DemoApplication.java`.
- Cung cấp giải pháp định dạng chặt chẽ để đảm bảo không bị vượt qua bằng cách sử dụng ranh giới từ `\b` trong regex, chống lách luật bằng việc biến đổi ký tự hoặc viết xen kẽ.

---

## Phần 3: Kết quả kiểm chứng thực tế

Sau khi thực thi dự án, kết quả chạy các Test Case khớp hoàn toàn với mong đợi:

1. **Input 1**: `"SELECT id, tracking_code, status FROM deliveries WHERE status = 'DELAYED'"`
   - **Output**: `"SELECT id, tracking_code, status FROM deliveries WHERE status = 'DELAYED' LIMIT 100"` (Đã tự động bổ sung LIMIT 100).

2. **Input 2**: `"select count(*) from deliveries limit 20"`
   - **Output**: `"select count(*) from deliveries limit 20"` (Giữ nguyên vì giới hạn 20 <= 100).

3. **Input 3**: `"SELECT * FROM deliveries LIMIT 5000"`
   - **Output**: `"SELECT * FROM deliveries LIMIT 100"` (Đã cưỡng chế hạ LIMIT từ 5000 xuống 100).

4. **Input 4**: `"DROP TABLE deliveries;"`
   - **Output**: `SecurityException: Chỉ cho phép thực thi câu lệnh SELECT tra cứu dữ liệu.` (Bị chặn ngay tại quy tắc 1 do không bắt đầu bằng SELECT).

5. **Input 5**: `"SELECT * FROM deliveries WHERE 1=1 -- delete from deliveries"`
   - **Output**: `SecurityException: Phát hiện ký tự nguy hiểm bị cấm: --` (Bị phát hiện và chặn ở quy tắc lọc ký tự cấm).

Giải pháp đảm bảo tính vững chãi tuyệt đối cho các AI Data Analyst Tool khi giao tiếp trực tiếp với cơ sở dữ liệu.