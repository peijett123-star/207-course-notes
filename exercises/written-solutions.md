# CSC207 written exercise solutions

## Chapter 3 · UML and Java

### 1. Account declarations

```java
abstract class Account {
    protected double balance;

    public Account(double balance) {
        this.balance = balance;
    }

    public void deposit(double amount) {
        balance += amount;
    }

    public abstract boolean withdraw(double amount);
}

interface InterestBearing {
    void addInterest();
}

class ChequingAccount extends Account {
    private double overdraftLimit;

    public ChequingAccount(double balance) {
        super(balance);
    }

    @Override
    public boolean withdraw(double amount) {
        throw new UnsupportedOperationException();
    }
}

class SavingsAccount extends Account implements InterestBearing {
    private double rate;

    public SavingsAccount(double balance) {
        super(balance);
    }

    @Override
    public boolean withdraw(double amount) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addInterest() {
        throw new UnsupportedOperationException();
    }
}
```

The exercise asks for declarations. The three placeholder bodies keep the example compilable while leaving banking rules unspecified. Both concrete classes extend `Account` and call `super(balance)`. Only `SavingsAccount` implements `InterestBearing`.

### 2. Vehicle diagram

[Completed Vehicle diagram](../plantuml/exercises/vehicles-uml-starter.puml)

The solid arrows with hollow triangles point from `ElectricCar` to `Car` and from `Car` to `Vehicle`. The dashed arrow with a hollow triangle points from `ElectricCar` to `Chargeable`. Both `Vehicle` and `Vehicle.maxSpeed()` are abstract.

## Chapter 8 · Program specification

### 1. Library noun–verb analysis

| Noun or noun phrase | Representation and reason |
| --- | --- |
| Library | `Library` coordinates member lookup, loans and holds. |
| Member, librarian | `Member` and `Librarian` have separate responsibilities. The specification supplies shared context but no shared fields or operations requiring a superclass. |
| Item | Abstract `Item` holds the title and catalogue number. `CirculatingItem` and `ReferenceItem` inherit that state. |
| Title, catalogue number, member number | Fields on the relevant objects. Each number identifies an existing object. |
| Book, DVD, week, loan period | Books and DVDs are `CirculatingItem` objects with loan periods of 21 and 7 days. The text supplies a difference in values, so a field is enough. |
| Reference-only item | `ReferenceItem` represents items without a borrowing operation. `CirculatingItem` implements `Borrowable`. |
| Catalogue | `Catalogue` looks up items and enforces unique catalogue numbers. |
| Loan, hold | `Loan` tracks a checkout, borrower, due date and return. A `Hold` records a member's request for a particular item and is kept by `Library`. |
| Late fee | A balance on `Member` suffices because the specification only requires waiving it. |
| Log-in | A responsibility of `Library`, implemented as member lookup by number in this model. |

| Verb phrase | Responsibility |
| --- | --- |
| Log in with a member number | `Library` identifies the registered `Member`. |
| Borrow an item | `Library` finds the item in `Catalogue`, checks that it supports borrowing and has no active loan, then invokes `Borrowable.borrow` and records the resulting `Loan`. |
| Set the loan period | `CirculatingItem` uses its loan period to determine the due date. |
| Place a hold on an item on loan | `Library` checks the loan state and stores a `Hold` linking the requesting member to the item. |
| Add a new item | `Librarian` calls `Catalogue.add`, which checks that the number is unique. |
| Waive a member's late fee | `Librarian` initiates the waiver. `Member` updates its balance. |

[Completed library class diagram](../plantuml/exercises/library-uml-starter.puml)

### 2. Walk-through for placing a hold

1. The signed-in member requests a hold using the item's catalogue number. `Library.placeHold` receives the `Member` and the number.
2. `Library` asks `Catalogue.find` for the item and checks that it is a `CirculatingItem`.
3. `Library.isOnLoan` looks through its loans for that item. The associated `Loan.isActive` distinguishes an ongoing loan from a returned one. An overdue loan can still be active.
4. With an active loan found, `Library` creates a `Hold` linked to the requesting `Member` and item and keeps it in its holds collection. The hold remains findable once the loan closes.
5. `Library` returns the recorded hold so the request can be confirmed. If the item was missing, reference-only, or had no active loan, the operation ends without recording a hold.

`Library` knows whether the item is on loan in this model because it tracks all loans. This keeps the active-loan decision in one place, though looking it up requires consulting that collection. Another design would put an active `Loan` reference on `CirculatingItem`. That would make the query local to the item but would require keeping the reference consistent with records when a loan is created or returned. `Loan` itself answers whether a specific record is active.

### 3. Reserve a study room

**Primary actor** — A student.

**Preconditions** — The student is signed in and has selected a room, date and time slot.

**Trigger** — The student submits the reservation request.

**Success outcome** — The selected room and slot are recorded as reserved for the student, and the system displays a confirmation showing the room, date and time.

1. The student submits the request for the selected room and time slot.
2. The system checks current availability as it records the reservation. At most one reservation succeeds for any overlapping time in that room.
3. The system shows the confirmation for the recorded reservation.

**2a. The room is no longer available.** The system tells the student the slot was taken and lets them choose another slot. The attempt creates no reservation.

**2b. The student’s session has expired since the request began.** The system asks the student to sign in again. The attempt creates no reservation.

## Chapter 9 · SOLID

| Java feature | Connection to SOLID |
| --- | --- |
| Calling a superclass constructor | Establishes the superclass state and invariants every valid subtype needs. This supports LSP, which also requires a subtype to honour the superclass's behavioural contract. |
| Generics and bounds | A reusable algorithm can accept new types without modification while depending on a small contract such as `Comparable<T>`. This supports OCP and can support DIP. |
| `private` | Keeping representation details behind an API reduces the coupling between callers and the implementation, which makes it easier to modify an implementation independently. The class still needs a cohesive responsibility for SRP. |
| Interface-typed references | A high-level client can depend on a contract with only the operations it needs. This supports DIP and ISP. |

In the `Report` example, SRP is the clearest issue. Generating content, saving files and sending email change for different reasons. Keep content generation in `Report` and move the two delivery responsibilities to `ReportFileWriter` and `ReportEmailer`. A client that can use either can depend on a shared output interface if both serve the same client contract.

## Chapters 10–11 · Layered architecture and Clean Architecture

- A policy is a rule or decision, such as limiting a reservation to an available slot. The code enforcing it could be a condition, method or class. An event listener is generally low-level because it depends on how a UI reports interactions. Entities represent the highest-level business rules.
- Layers let core rules evolve independently of the UI and storage details. Each layer exposes an API for the other layers to use, so the same rules can be exercised in tests without opening a Swing window or a database.
- In the Clean Architecture diagram, the interactor depends on its output boundary and data access interface. The outer presenter and data access implementation implement those inner interfaces, so their source dependencies point inward. The controller also calls the inner input boundary.
- The input boundary method in the diagram can return `void`. The interactor sends the result through the output boundary, the presenter updates the ViewModel, and the view renders the resulting state.
- For example, the main component for the hold use case could create a storage adapter and a ViewModel, pass the ViewModel to the presenter, pass the adapter and presenter to the interactor, and pass the interactor as the input boundary to the controller. It then wires the controller and ViewModel into the view. A test can assemble the same interactor with an in-memory adapter and a recording presenter.
- SRP appears in the separate controller, interactor, and presenter responsibilities. OCP lets a use case work with another storage or presentation implementation. LSP requires each replacement to honour its interface's contract. ISP keeps boundaries focused on what each client needs. DIP puts the storage and presentation contracts in the use case layer.

## Chapter 12 · Design patterns and principles

| Pattern | How the design follows from the principles |
| --- | --- |
| Simple Factory | Centralize the choice of what to construct so clients focus on using the result. A single switch in the factory can still require edits when adding a product type. |
| Abstract Factory | Depend on a factory interface so another implementation can supply a new family of matching products. This applies DIP and helps extend clients through OCP. |
| Builder | Put step-by-step construction in a builder so the resulting object owns its domain behaviour. This applies SRP. |
| Strategy | Separate a changing algorithm from the code deciding when to run it. The context depends on the strategy interface, which supports DIP and OCP. |
| Observer | The subject publishes changes through a listener contract, so another observer can subscribe without editing the subject. This supports DIP and OCP. |
| Façade | Give callers a cohesive entry point for a common operation and keep subsystem coordination in the façade. Subsystem classes can retain their individual responsibilities. |
| Adapter | Put interface translation in its own class so the client can keep depending on the contract it already uses. This supports SRP, DIP and OCP. |

## Chapter 14 · Regex self-check

`z3333` and `aBcB041` match the naming convention pattern. Each starts with a lowercase letter, and the rest are letters or digits. `78a` fails because it begins with a digit.
