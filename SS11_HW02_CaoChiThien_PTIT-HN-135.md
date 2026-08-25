> Task :compileJava
> Task :processResources UP-TO-DATE
> Task :classes
> Task :compileTestJava
> Task :processTestResources NO-SOURCE
> Task :testClasses
> Task :test
BUILD SUCCESSFUL in 8s
4 actionable tasks: 3 executed, 1 up-to-date
Consider enabling configuration cache to speed up this build: https://docs.gradle.org/9.5.1/userguide/configuration_cache_enabling.html
1:28:08 PM: Execution finished ':test --tests "com.res.session11_b1.LlmCostCalculatorTest"'.


Kiểu `float` và `double` trong Java vi phạm nguyên tắc tính toán tài chính do được thiết kế theo chuẩn **IEEE 754** nhằm tối ưu hóa hiệu năng tính toán số học dấu phẩy động trên phần cứng, đánh đổi độ chính xác tuyệt đối lấy phạm vi biểu diễn lớn và tốc độ.

---

**Bản chất toán học: Sự xung đột giữa Hệ thập phân và Hệ nhị phân**

Trong hệ thập phân (cơ số 10), một phân số tối giản $\frac{a}{b}$ chỉ có thể biểu diễn hữu hạn sau dấu phẩy nếu mẫu số $b$ chỉ chứa các ước nguyên tố là $2$ và $5$ (vì $10 = 2 \times 5$).

* Các số như $0.5 = \frac{1}{2}$ hay $0.125 = \frac{1}{8}$ có biểu diễn hữu hạn trong cả hệ thập phân và nhị phân.
* Trong hệ nhị phân (cơ số 2), một phân số chỉ có biểu diễn hữu hạn nếu mẫu số $b$ là lũy thừa của $2$ ($2^n$).

Phân số đại diện cho tiền tệ phổ biến nhất như $0.1 = \frac{1}{10}$ khi chuyển sang nhị phân sẽ trở thành **số thập phân vô hạn tuần hoàn**:

$$0.1_{10} = 0.00011001100110011..._2$$

---

**Cấu trúc lưu trữ IEEE 754 và Lỗi làm tròn (Rounding Error)**

Chuẩn IEEE 754 phân bổ số bit cố định để lưu một số thực:

* **`float` (32-bit):** 1 bit dấu, 8 bit mũ, 23 bit định trị (fraction/mantissa).
* **`double` (64-bit):** 1 bit dấu, 11 bit mũ, 52 bit định trị.

Do số bit định trị có giới hạn, chuỗi nhị phân vô hạn tuần hoàn buộc phải bị cắt ngắn và làm tròn tại bit cuối cùng.

| Giá trị thập phân | Giá trị lưu trữ thực tế trong `double` (IEEE 754) | Sai số xấp xỉ |
| --- | --- | --- |
| `0.1` | `0.1000000000000000055511151231257827021181583404541015625` | $+5.55 \times 10^{-18}$ |
| `0.2` | `0.200000000000000011102230246251565404236316680908203125` | $+1.11 \times 10^{-17}$ |
| `0.3` | `0.299999999999999988897769753748434595763683319091796875` | $-1.11 \times 10^{-17}$ |

Khi thực hiện phép tính `0.1 + 0.2` trong Java:

* Kết quả thu được: `0.30000000000000004` thay vì `0.3`.
* Phép so sánh logic `(0.1 + 0.2 == 0.3)` trả về `false`.

---

**Tại sao vi phạm nguyên tắc tính toán tài chính?**

* **Lỗi tích lũy (Compounding / Cumulative Error):** Trong các hệ thống tài chính xử lý hàng triệu giao dịch mỗi ngày (tính lãi suất kép, tỷ giá hối đoái, chia cổ tức), các sai số siêu nhỏ ở bit cuối cùng sẽ tích tụ và khuếch đại thành chênh lệch sổ sách kế toán rất lớn.
* **Quy tắc làm tròn tài chính không đồng nhất:** Các chuẩn tài chính quốc tế (GAAP, IFRS) yêu cầu các quy tắc làm tròn rõ ràng như `HALF_EVEN` (Banker's rounding), `HALF_UP`, hoặc cắt ngọn theo số chữ số thập phân pháp lý. `double` thực hiện làm tròn ngầm định ở tầng phần cứng nhị phân, không thể kiểm soát theo luật kế toán.
* **Mất tính kết hợp và giao hoán (Loss of Associativity):** Với số thực IEEE 754, biểu thức `(a + b) + c` có thể cho ra kết quả khác với `a + (b + c)` nếu các đại lượng có độ lớn chênh lệch đáng kể (ví dụ cộng 0.01 vào 1,000,000,000).

---

**Giải pháp chuẩn trong Java**

Sử dụng `BigDecimal` để biểu diễn các đại lượng tài chính vì lớp này lưu trữ các chữ số thập phân chính xác tuyệt đối theo hệ cơ số 10 và cho phép cấu hình rõ ràng chế độ làm tròn (`RoundingMode`).

```java
// SAI: Tiếp tục truyền sai số nhị phân vào BigDecimal
BigDecimal wrong = new BigDecimal(0.1); // Lưu 0.10000000000000000555...

// ĐÚNG: Khởi tạo từ String hoặc factory method
BigDecimal correct1 = new BigDecimal("0.1");
BigDecimal correct2 = BigDecimal.valueOf(0.1); // Tương đương new BigDecimal(Double.toString(0.1))

```