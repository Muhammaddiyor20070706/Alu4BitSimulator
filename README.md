# 4-Bit Ripple-Carry ALU & 7-Segment Decoder Studio (Kotlin + Jetpack Compose)

**Cyber University — "Diskret tuzilmalar" fani, 4-Loyiha (M6: NAND, NOR, XOR, XNOR, Half Adder, Full Adder)**

## Loyiha maqsadi
Faqat bazaviy mantiqiy darvozalar (`AND`, `OR`, `NOT`, `XOR`, `NAND`, `NOR`) yordamida (tayyor arifmetik `+`/`-` yoki butun sonli bit-operatsiyalarsiz) ishlaydigan **4-bitli Arifmetik-Mantiqiy Qurilma (ALU)** va **Karnaugh xaritasi (K-map) asosida minimallashtirilgan 7-segmentli indikator dekoderi** mobil simulyatori.

## Asosiy imkoniyatlar
1. **ALU Simulyatori (`ALU` tab):**
   - `A[3:0]` va `B[3:0]` kirish registrlarini bitma-bit boshqarish (`b3..b0`) va ishorasiz (`0..15`) / ishorali (`-8..+7`) ko‘rsatkichlar.
   - 5 ta OpCode: `000 (ADD)`, `001 (SUB)`, `010 (AND)`, `011 (OR)`, `100 (XOR)`.
   - 4 bosqichli **Ripple-Carry Full Adder** (`FA0 LSB → FA3 MSB`) zanjiri va har bir bosqichning ichki `HA1`, `HA2`, `OR` darvozalarini tekshirish oynasi.
   - Holat bayroqlari: `Cout`, `Borrow` (`SUB` uchun), `Zero`, `Ovfl` (`C₃ ⊕ C₄`), `Neg`.
   - Real vaqtdagi **7-segmentli LED displey** (`a..g` chiqishlari bilan).
2. **Darvoza darajasidagi Sxema (`Sxema` tab):**
   - Half Adder, Full Adder (2×HA + OR) va 4-bitli kaskad sxemalarining IEEE/ANSI darvozalar chizmasi jonli HIGH/LOW signallar bilan.
3. **K-Xarita va Rostlik Jadvallari (`K-Xarita` tab):**
   - `a–g` segmentlarining 4×4 Karnaugh xaritasi, Prime Implicant guruhlari, minimal SOP tenglamalari va `0–F` hex rostlik jadvali.
4. **Avto-sinov va Chegaraviy holatlar (`Sinov` tab):**
   - Barcha `16 × 16 × 5 = 1,280` ALU kombinatsiyasi va `16` ta 7-segment holatini bir bosishda to‘liq tekshirish (`1,296` test).
   - Qarshi misollar (Overflow, Carry+Zero wrap, Borrow, `4-rasm` namunasi) ni bir bosishda ALUga yuklash.

## K-Xarita bilan minimallashtirilgan 7-Segment SOP tenglamalari
Kirishlar: `A=S₃ (MSB), B=S₂, C=S₁, D=S₀ (LSB)`
- `a = A'C + B'D' + AD' + AB'C' + BC + A'BD`
- `b = A'B' + A'C'D' + A'CD + AC'D + AB'D'`
- `c = AB' + A'B + C'D + A'D + A'C'`
- `d = BC'D + AC' + B'CD + A'CD' + B'C'D' + ABD'`
- `e = CD' + B'D' + AB + AC`
- `f = C'D' + A'BC' + AB' + AC + BCD'`
- `g = AB' + AD + CD' + B'C + A'BC'`

## Tuzilishi
- `app/src/main/java/uz/cyber/alu4bit/engine/` — sof mantiqiy darvozalar, Half/Full Adder, 4-bit ALU, K-xarita 7-segment dekoderi va to‘liq verifikatsiya moduli.
- `app/src/main/java/uz/cyber/alu4bit/ui/` — Jetpack Compose Material 3 interfeysi, Canvas sxemalari va K-xarita vizualizatori.
- `app/src/test/java/uz/cyber/alu4bit/` — JUnit testlar to‘plami (`1,296` ta to‘liq kombinatsion tekshiruv).

## Ishga tushirish va Testlash
```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```
